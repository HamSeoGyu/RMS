package com.robot4.rms.code.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_code")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TbCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "code_id")
    private Integer codeId;

    @Column(name = "code_group_cd", nullable = false, length = 50)
    private String codeGroupCd;

    @Column(name = "code_group_name", nullable = false, length = 100)
    private String codeGroupName;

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

    public static TbCode create(
            String codeGroupCd,
            String codeGroupName,
            String activeYn,
            String remark
    ) {
        TbCode code = new TbCode();

        LocalDateTime now = LocalDateTime.now();

        code.codeGroupCd = codeGroupCd;
        code.codeGroupName = codeGroupName;
        code.activeYn = activeYn == null ? "Y" : activeYn;
        code.remark = remark;
        code.createdAt = now;
        code.updatedAt = now;
        code.deletedYn = "N";

        return code;
    }

    public void update(
            String codeGroupName,
            String activeYn,
            String remark
    ) {
        if (codeGroupName != null) {
            this.codeGroupName = codeGroupName;
        }

        if (activeYn != null) {
            this.activeYn = activeYn;
        }

        if (remark != null) {
            this.remark = remark;
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.deletedYn = "Y";
        this.activeYn = "N";
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}