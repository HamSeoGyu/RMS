package com.robot4.rms.rental.dto;

public record RentalSearchCondition(
        Integer centerId,
        String rentalStatusCd,
        String approvalStatusCd,
        String searchKeyword
) {
}