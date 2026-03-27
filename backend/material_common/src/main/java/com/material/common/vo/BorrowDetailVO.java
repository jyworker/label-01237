package com.material.common.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class BorrowDetailVO implements Serializable {

    private Integer borrowId;

    private String materialName;

    private String borrower;

    private Integer stockCount;

    private LocalDate borrowDate;

    /**
     * 后端格式化输出: 借阅记录id - 资料名 - 借阅人 - 资料库存
     */
    private String formatted;

    public String toFormatString() {
        return borrowId + " - " + 
               (materialName != null ? materialName : "未知资料") + " - " + 
               (borrower != null ? borrower : "未知借阅人") + " - " + 
               (stockCount != null ? stockCount : 0);
    }

    /**
     * 构建格式化字段
     */
    public void buildFormatted() {
        this.formatted = toFormatString();
    }
}
