package com.robot4.rms.account.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AccountUser 계정 잠금(OWASP A01 대응) 로직 단위 테스트.
 *
 * 배경:
 *   로그인 실패가 무제한 허용되면 브루트포스 공격에 취약해진다.
 *   incrementFailedLoginCount()는 실패 횟수를 누적하다가
 *   MAX_FAILED_LOGIN_COUNT(5회)에 도달하면 계정을 잠근다(lockedYn = "Y").
 *
 * 참고:
 *   AccountUser는 리포지토리 없이도 순수 자바 객체 상태만으로 검증 가능한
 *   엔티티 메서드라서, Mockito로 다른 계층을 mock할 필요가 없다.
 *   (다른 3개 테스트와 달리 가장 단순한 형태의 단위 테스트다.)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountUser 계정 잠금 로직")
class AccountUserTest {

    @Test
    @DisplayName("로그인 실패 횟수가 4회일 때는 계정이 잠기지 않는다")
    void 실패_4회까지는_잠기지_않는다() {
        // Given
        AccountUser account = newAccountUser();

        // When
        for (int i = 0; i < 4; i++) {
            account.incrementFailedLoginCount();
        }

        // Then
        assertThat(account.getFailedLoginCount()).isEqualTo(4);
        assertThat(account.getLockedYn()).isEqualTo("N");
    }

    @Test
    @DisplayName("로그인 실패 횟수가 5회가 되는 순간 계정이 잠긴다")
    void 실패_5회째에_계정이_잠긴다() {
        // Given
        AccountUser account = newAccountUser();

        // When
        for (int i = 0; i < 5; i++) {
            account.incrementFailedLoginCount();
        }

        // Then
        assertThat(account.getFailedLoginCount()).isEqualTo(5);
        assertThat(account.getLockedYn()).isEqualTo("Y");
    }

    @Test
    @DisplayName("이미 5회 이상 실패해서 잠긴 상태에서 실패가 더 쌓여도 잠금은 유지된다")
    void 잠금_이후_추가_실패해도_계속_잠긴_상태다() {
        // Given
        AccountUser account = newAccountUser();
        for (int i = 0; i < 5; i++) {
            account.incrementFailedLoginCount();
        }

        // When
        account.incrementFailedLoginCount(); // 6번째 실패

        // Then
        assertThat(account.getFailedLoginCount()).isEqualTo(6);
        assertThat(account.getLockedYn()).isEqualTo("Y");
    }

    @Test
    @DisplayName("로그인에 성공하면 실패 횟수가 0으로 초기화된다")
    void 로그인_성공시_실패횟수가_초기화된다() {
        // Given
        AccountUser account = newAccountUser();
        account.incrementFailedLoginCount();
        account.incrementFailedLoginCount();
        account.incrementFailedLoginCount();

        // When
        account.updateLastLoginAt();

        // Then
        assertThat(account.getFailedLoginCount()).isZero();
        assertThat(account.getLastLoginAt()).isNotNull();
    }

    @Test
    @DisplayName("삭제되지 않고, 활성화되어 있고, 잠기지 않은 계정만 사용 가능하다")
    void 사용가능_계정_조건을_정확히_판별한다() {
        // Given: 정상 계정
        AccountUser normal = newAccountUser();

        // Given: 잠긴 계정
        AccountUser locked = newAccountUser();
        for (int i = 0; i < 5; i++) {
            locked.incrementFailedLoginCount();
        }

        // Then
        assertThat(normal.isUsableAccount()).isTrue();
        assertThat(locked.isUsableAccount()).isFalse();
    }

    /**
     * AccountUser는 생성자가 protected(NoArgsConstructor)이고
     * 정적 팩토리(of 등)가 없어서, 리플렉션으로 초기 상태(failedLoginCount=0,
     * lockedYn="N" 등)를 직접 세팅한다.
     * 실제 운영 코드에서는 AuthService 등에서 이미 저장된 엔티티를 조회해
     * 사용하므로 이 방식은 테스트 전용이다.
     */
    private AccountUser newAccountUser() {
        AccountUser account = new AccountUser();
        setField(account, "failedLoginCount", 0);
        setField(account, "lockedYn", "N");
        setField(account, "deletedYn", "N");
        setField(account, "activeYn", "Y");
        return account;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = AccountUser.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}