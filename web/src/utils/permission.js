import { getRole } from './auth'

// v-perm 权限指令：v-perm="['ADMIN']" 元素仅对指定角色可见
export default {
  mounted(el, binding) {
    const role = getRole()
    const roles = binding.value || []
    if (roles.length && !roles.includes(role)) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}
