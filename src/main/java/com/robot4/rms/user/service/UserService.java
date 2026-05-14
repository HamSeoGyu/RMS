package com.robot4.rms.user.service;

import com.robot4.rms.user.dto.UserActivationUpdateRequest;
import com.robot4.rms.user.dto.UserCommandResponse;
import com.robot4.rms.user.dto.UserCreateRequest;
import com.robot4.rms.user.dto.UserDetailResponse;
import com.robot4.rms.user.dto.UserListResponse;
import com.robot4.rms.user.dto.UserUpdateRequest;
import com.robot4.rms.user.entity.AppUser;
import com.robot4.rms.user.repository.AppUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final AppUserRepository appUserRepository;

    public UserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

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
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId));

        return toDetailResponse(user);
    }

    @Transactional
    public UserCommandResponse createUser(UserCreateRequest request) {
        AppUser user = AppUser.create(
                requireText(request.userName(), "사용자명은 필수입니다."),
                requireText(request.userPhone(), "사용자 연락처는 필수입니다."),
                request.birthDate(),
                normalize(request.gender()),
                normalize(request.address()),
                normalize(request.addressDetail()),
                normalize(request.zipCode()),
                request.joinedAt(),
                normalize(request.remark())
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
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId));

        user.update(
                normalize(request.userName()),
                normalize(request.userPhone()),
                request.birthDate(),
                normalize(request.gender()),
                normalize(request.address()),
                normalize(request.addressDetail()),
                normalize(request.zipCode()),
                request.joinedAt(),
                normalize(request.remark())
        );

        return new UserCommandResponse(user.getUserId());
    }

    @Transactional
    public void updateActivation(
            Integer userId,
            UserActivationUpdateRequest request
    ) {
        AppUser user = appUserRepository.findByUserIdAndDeletedYnN(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId));

        user.updateActivation(normalizeYn(request.activeYn(), "Y"));
    }

    @Transactional
    public void deleteUser(Integer userId) {
        AppUser user = appUserRepository.findByUserIdAndDeletedYnN(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId));

        user.delete();
    }

    private UserDetailResponse toDetailResponse(AppUser user) {
        return new UserDetailResponse(
                user.getUserId(),
                user.getUserName(),
                user.getUserPhone(),
                user.getBirthDate(),
                user.getGender(),
                user.getAddress(),
                user.getAddressDetail(),
                user.getZipCode(),
                user.getJoinedAt(),
                user.getRemark(),
                user.getActiveYn(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String requireText(String value, String message) {
        String normalized = normalize(value);

        if (normalized == null) {
            throw new IllegalArgumentException(message);
        }

        return normalized;
    }

    private String normalizeYn(String value, String defaultValue) {
        String normalized = normalize(value);

        if (normalized == null) {
            return defaultValue;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }

    private String normalizeYnNullable(String value) {
        String normalized = normalize(value);

        if (normalized == null) {
            return null;
        }

        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new IllegalArgumentException("activeYn은 Y 또는 N만 사용할 수 있습니다.");
        }

        return normalized;
    }
}