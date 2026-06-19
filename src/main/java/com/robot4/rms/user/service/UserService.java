package com.robot4.rms.user.service;

import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import com.robot4.rms.user.dto.*;
import com.robot4.rms.user.entity.AppUser;
import com.robot4.rms.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.robot4.rms.global.util.TextUtils.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository appUserRepository;

    public Page<UserListResponse> searchUsers(
            String activeYn,
            String searchKeyword,
            Pageable pageable
    ) {
        return appUserRepository.searchUsers(
                normalizeYnNullable(activeYn),
                normalize(searchKeyword),
                pageable
        );
    }

    public UserDetailResponse getUserDetail(Integer userId) {
        AppUser user = appUserRepository.findByUserIdAndDeletedYnN(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "userId=" + userId));

        return UserDetailResponse.from(user);
    }

    @Transactional
    public UserCommandResponse createUser(UserCreateRequest request) {
        AppUser user = AppUser.of(
                request,
                requireText(request.getUserName(), "사용자명은 필수입니다."),
                requireText(request.getUserPhone(), "사용자 연락처는 필수입니다."),
                normalize(request.getRemark())
        );

        AppUser savedUser = appUserRepository.save(user);

        return new UserCommandResponse(savedUser.getUserId());
    }

    @Transactional
    public UserCommandResponse updateUser(
            Integer userId,
            UserUpdateRequest request
    ) {
        AppUser user = appUserRepository.findByUserIdAndDeletedYnN(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "userId=" + userId));

        user.update(
                normalize(request.getUserName()),
                normalize(request.getUserPhone()),
                request.getBirthDate(),
                normalize(request.getGender()),
                normalize(request.getAddress()),
                normalize(request.getAddressDetail()),
                normalize(request.getZipCode()),
                request.getJoinedAt(),
                normalize(request.getRemark())
        );

        return new UserCommandResponse(user.getUserId());
    }

    @Transactional
    public void updateActivation(
            Integer userId,
            UserActivationUpdateRequest request
    ) {
        AppUser user = appUserRepository.findByUserIdAndDeletedYnN(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "userId=" + userId));

        user.updateActivation(normalizeYn(request.getActiveYn(), "Y"));
    }

    @Transactional
    public void deleteUser(Integer userId) {
        AppUser user = appUserRepository.findByUserIdAndDeletedYnN(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "userId=" + userId));

        user.delete();
    }

}