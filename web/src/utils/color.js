/**
 * 色彩工具库
 * ---------------------------------------------------------------
 * 主题引擎的底层能力：HEX / RGB / HSL 互转、混色、对比度，
 * 以及「由一个基准色派生整条色阶」的算法。
 *
 * 派生算法经过校准：由 #2f7a6c 派生的 900~050 色阶，
 * 与设计系统里手写的 --brand-* 数值几乎完全一致，
 * 因此换成任意新主色也能得到协调的配色。
 */

/** 数值裁剪 */
export function clamp(v, min, max) {
  return Math.min(max, Math.max(min, v))
}

/** HEX → RGB（支持 #rgb 简写） */
export function hexToRgb(hex) {
  let h = String(hex || '').trim().replace('#', '')
  if (h.length === 3) {
    h = h
      .split('')
      .map((c) => c + c)
      .join('')
  }
  if (!/^[0-9a-fA-F]{6}$/.test(h)) return { r: 0, g: 0, b: 0 }
  return {
    r: parseInt(h.slice(0, 2), 16),
    g: parseInt(h.slice(2, 4), 16),
    b: parseInt(h.slice(4, 6), 16)
  }
}

/** RGB → HEX */
export function rgbToHex(r, g, b) {
  const part = (v) => clamp(Math.round(v), 0, 255).toString(16).padStart(2, '0')
  return `#${part(r)}${part(g)}${part(b)}`
}

/** HEX → HSL（h: 0-360，s/l: 0-100） */
export function hexToHsl(hex) {
  const { r, g, b } = hexToRgb(hex)
  const rn = r / 255
  const gn = g / 255
  const bn = b / 255
  const max = Math.max(rn, gn, bn)
  const min = Math.min(rn, gn, bn)
  const d = max - min
  const l = (max + min) / 2
  let h = 0
  let s = 0
  if (d !== 0) {
    s = l > 0.5 ? d / (2 - max - min) : d / (max + min)
    if (max === rn) h = (gn - bn) / d + (gn < bn ? 6 : 0)
    else if (max === gn) h = (bn - rn) / d + 2
    else h = (rn - gn) / d + 4
    h *= 60
  }
  return { h, s: s * 100, l: l * 100 }
}

/** HSL → HEX */
export function hslToHex(h, s, l) {
  const hh = (((h % 360) + 360) % 360) / 360
  const ss = clamp(s, 0, 100) / 100
  const ll = clamp(l, 0, 100) / 100
  if (ss === 0) {
    const v = Math.round(ll * 255)
    return rgbToHex(v, v, v)
  }
  const q = ll < 0.5 ? ll * (1 + ss) : ll + ss - ll * ss
  const p = 2 * ll - q
  const hue2rgb = (t) => {
    let tt = t
    if (tt < 0) tt += 1
    if (tt > 1) tt -= 1
    if (tt < 1 / 6) return p + (q - p) * 6 * tt
    if (tt < 1 / 2) return q
    if (tt < 2 / 3) return p + (q - p) * (2 / 3 - tt) * 6
    return p
  }
  return rgbToHex(
    hue2rgb(hh + 1 / 3) * 255,
    hue2rgb(hh) * 255,
    hue2rgb(hh - 1 / 3) * 255
  )
}

/** 在 HSL 空间调整明度/饱和度 */
export function shade(hex, { l, s } = {}) {
  const c = hexToHsl(hex)
  return hslToHex(c.h, s === undefined ? c.s : s, l === undefined ? c.l : l)
}

/** 与白色混合，ratio 为混入比例（0~1） */
export function mixWhite(hex, ratio) {
  const { r, g, b } = hexToRgb(hex)
  const k = clamp(ratio, 0, 1)
  return rgbToHex(r + (255 - r) * k, g + (255 - g) * k, b + (255 - b) * k)
}

/** 与黑色混合，ratio 为混入比例（0~1） */
export function mixBlack(hex, ratio) {
  const { r, g, b } = hexToRgb(hex)
  const k = clamp(ratio, 0, 1)
  return rgbToHex(r * (1 - k), g * (1 - k), b * (1 - k))
}

/** 与目标色混合，ratio 为目标色占比 */
export function mix(a, b, ratio) {
  const c1 = hexToRgb(a)
  const c2 = hexToRgb(b)
  const k = clamp(ratio, 0, 1)
  return rgbToHex(
    c1.r + (c2.r - c1.r) * k,
    c1.g + (c2.g - c1.g) * k,
    c1.b + (c2.b - c1.b) * k
  )
}

/** WCAG 相对亮度 */
export function luminance(hex) {
  const { r, g, b } = hexToRgb(hex)
  const f = (v) => {
    const x = v / 255
    return x <= 0.03928 ? x / 12.92 : Math.pow((x + 0.055) / 1.055, 2.4)
  }
  return 0.2126 * f(r) + 0.7152 * f(g) + 0.0722 * f(b)
}

/** 对比度 */
export function contrastRatio(a, b) {
  const la = luminance(a)
  const lb = luminance(b)
  const hi = Math.max(la, lb)
  const lo = Math.min(la, lb)
  return (hi + 0.05) / (lo + 0.05)
}

/** 在背景色上挑选可读的前景色（黑或白） */
export function readableOn(bg) {
  return contrastRatio(bg, '#ffffff') >= contrastRatio(bg, '#161a18') ? '#ffffff' : '#161a18'
}

/**
 * 由基准色生成完整色阶（900 → 050）
 * 深色档：压暗并略微提升饱和度
 * 浅色档：提亮并快速降低饱和度，避免出现「脏色」
 */
export function buildScale(base) {
  const { h, s, l } = hexToHsl(base)
  const span = 100 - l
  const steps = [
    ['900', l * 0.3, s * 1.06],
    ['800', l * 0.52, s * 1.06],
    ['700', l * 0.76, s * 1.02],
    ['600', l, s],
    ['500', l + span * 0.28, s * 0.94],
    ['400', l + span * 0.46, s * 0.86],
    ['300', l + span * 0.62, s * 0.66],
    ['200', l + span * 0.75, s * 0.46],
    ['100', l + span * 0.86, s * 0.3],
    ['050', l + span * 0.93, s * 0.18]
  ]
  const out = {}
  steps.forEach(([key, ll, ss]) => {
    out[key] = hslToHex(h, clamp(ss, 0, 100), clamp(ll, 0, 99))
  })
  return out
}

/**
 * 由背景色派生中性色阶（表面 / 边框 / 文字）
 * 保持与背景同色相，让页面呈现统一的「温度」
 */
export function buildNeutrals(bg) {
  const { h, s } = hexToHsl(bg)
  const n = (l, ratio) => hslToHex(h, clamp(s * ratio, 0, 22), l)
  return {
    surface: n(99.4, 0.16),
    'surface-muted': n(97.6, 0.22),
    'surface-sunken': n(94.2, 0.34),
    border: n(89.6, 0.5),
    'border-strong': n(82.5, 0.62),
    'text-1': n(13.5, 0.16),
    'text-2': n(39, 0.12),
    'text-3': n(59.5, 0.1)
  }
}

/**
 * Element Plus 语义色阶
 * light-N = 与白色混合 N%，dark-2 = 与黑色混合 20%
 * 与 Element Plus 内置算法保持一致
 */
export function buildElColor(name, base) {
  const { r, g, b } = hexToRgb(base)
  return {
    [`--el-color-${name}`]: base,
    [`--el-color-${name}-rgb`]: `${r}, ${g}, ${b}`,
    [`--el-color-${name}-light-3`]: mixWhite(base, 0.3),
    [`--el-color-${name}-light-5`]: mixWhite(base, 0.5),
    [`--el-color-${name}-light-7`]: mixWhite(base, 0.7),
    [`--el-color-${name}-light-8`]: mixWhite(base, 0.8),
    [`--el-color-${name}-light-9`]: mixWhite(base, 0.9),
    [`--el-color-${name}-dark-2`]: mixBlack(base, 0.2)
  }
}

/** 十六进制规范化，统一为 #rrggbb */
export function normalizeHex(hex) {
  const { r, g, b } = hexToRgb(hex)
  return rgbToHex(r, g, b)
}

/** 简易颜色格式校验 */
export function isValidHex(hex) {
  return /^#?([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$/.test(String(hex || '').trim())
}
