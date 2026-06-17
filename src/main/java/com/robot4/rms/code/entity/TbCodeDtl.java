package com.robot4.rms.code.entity;

import com.robot4.rms.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "tb_code_dtl",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_tb_code_dtl",
                columnNames = {"code_id", "code_value_cd"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TbCodeDtl extends BaseEntity {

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

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public static TbCodeDtl create(
            Integer codeId,
            String codeValueCd,
            String codeName,
            Integer sortOrder,
            String activeYn,
            String remark
    ) {
        TbCodeDtl detail = new TbCodeDtl();

        detail.codeId = codeId;
        detail.codeValueCd = codeValueCd;
        detail.codeName = codeName;
        detail.sortOrder = sortOrder;
        detail.activeYn = activeYn == null ? "Y" : activeYn;
        detail.remark = remark;
        detail.deletedYn = "N";

        return detail;
    }

    public void update(
            String codeName,
            Integer sortOrder,
            String activeYn,
            String remark
    ) {
        if (codeName != null) {
            this.codeName = codeName;
        }

        if (sortOrder != null) {
            this.sortOrder = sortOrder;
        }

        if (activeYn != null) {
            this.activeYn = activeYn;
        }

        if (remark != null) {
            this.remark = remark;
        }
    }

    public void delete() {
        LocalDateTime now = LocalDateTime.now();
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = now;
    }
}