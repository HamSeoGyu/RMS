package com.robot4.rms.code.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_code_dtl")
public class TbCodeDtl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "code_dtl_id")
    private Integer codeDtlId;

    @Column(name = "code_id", nullable = false)
    private Integer codeId;

    @Column(name = "code_value_cd", nullable = false, length = 50)
    private String codeValueCd;

    @Column(name = "code_name", nullable = false, length = 100)
    private String codeName;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    protected TbCodeDtl() {
    }

    public Integer getCodeDtlId() {
        return codeDtlId;
    }
}