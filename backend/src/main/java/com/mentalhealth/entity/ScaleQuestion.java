package com.mentalhealth.entity;


public class ScaleQuestion extends BaseEntity {

            private Long scaleId;
      private Integer questionNo;
      private String content;
      private String options;
      private Integer sort;

                  public Long getScaleId() { return scaleId; }
      public void setScaleId(Long scaleId) { this.scaleId = scaleId; }
      public Integer getQuestionNo() { return questionNo; }
      public void setQuestionNo(Integer questionNo) { this.questionNo = questionNo; }
      public String getContent() { return content; }
      public void setContent(String content) { this.content = content; }
      public String getOptions() { return options; }
      public void setOptions(String options) { this.options = options; }
      public Integer getSort() { return sort; }
      public void setSort(Integer sort) { this.sort = sort; }

    public ScaleQuestion() {}
}
