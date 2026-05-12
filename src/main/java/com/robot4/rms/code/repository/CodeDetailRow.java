package com.robot4.rms.code.repository;

public interface CodeDetailRow {

    Integer getCodeDtlId();

    Integer getCodeId();

    String getCodeGroupCd();

    String getCodeGroupName();

    String getCodeValueCd();

    String getCodeName();

    Integer getSortOrder();

    String getRemark();
}