package edu.nxu.miaoji.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.dto.CatDetail;
import edu.nxu.miaoji.dto.CatSaveRequest;
import edu.nxu.miaoji.entity.Cat;
import edu.nxu.miaoji.entity.User;
import edu.nxu.miaoji.repository.CatRepository;
import edu.nxu.miaoji.repository.FeedingLogRepository;
import edu.nxu.miaoji.repository.SpotRepository;
import edu.nxu.miaoji.repository.UserRepository;

class CatServiceTest {

    private CatRepository catRepository;
    private FeedingLogRepository feedingLogRepository;
    private SpotRepository spotRepository;
    private UserRepository userRepository;
    private CatService service;

    @BeforeEach
    void setUp() {
        catRepository = mock(CatRepository.class);
        feedingLogRepository = mock(FeedingLogRepository.class);
        spotRepository = mock(SpotRepository.class);
        userRepository = mock(UserRepository.class);
        service = new CatService(catRepository, feedingLogRepository, spotRepository, userRepository);
        when(feedingLogRepository.findTop3ByCatIdOrderByFedAtDescIdDesc(any())).thenReturn(List.of());
    }

    @Test
    void createNormalizesTextAndPhotoSnapshotAndSetsAuditFields() {
        User owner = user(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(catRepository.saveAndFlush(any(Cat.class))).thenAnswer(invocation -> {
            Cat value = invocation.getArgument(0);
            if (value.getId() == null) {
                value.setId(77L);
            }
            return value;
        });
        CatSaveRequest request = new CatSaveRequest("  橘子 ", "母", " 橘白 ", " 贪吃 ", "亲人", "健康", 0, "在校",
                " 图书馆常客 ", " 第一次见到它 ", " /uploads/cats/cover.png ",
                List.of("/uploads/cats/a.png", "/uploads/cats/cover.png", "/uploads/cats/a.png", "/uploads/cats/b.jpg"),
                null);

        CatDetail detail = service.create(1L, request);

        assertThat(detail.id()).isEqualTo(77L);
        assertThat(detail.name()).isEqualTo("橘子");
        assertThat(detail.coatColor()).isEqualTo("橘白");
        assertThat(detail.relationshipNote()).isEqualTo("图书馆常客");
        assertThat(detail.coverPath()).isEqualTo("/uploads/cats/cover.png");
        assertThat(detail.photos()).extracting("path").containsExactly("/uploads/cats/a.png", "/uploads/cats/b.jpg");
        assertThat(detail.photos()).extracting("sortOrder").containsExactly(0, 1);
        assertThat(detail.createdBy().id()).isEqualTo(1L);
        assertThat(detail.createdAt()).isNotNull();
        assertThat(detail.updatedAt()).isNotNull();
        assertThat(detail.recentFeedings()).isEmpty();
    }

    @Test
    void updateAndDeleteRejectNonOwnerBeforeMakingChanges() {
        Cat existing = cat(9L, user(2L));
        existing.setName("原名字");
        when(catRepository.findById(9L)).thenReturn(Optional.of(existing));

        assertBusiness(() -> service.update(1L, 9L, validRequest()), ErrorCode.FORBIDDEN, "只能修改自己创建的猫咪档案");
        assertThat(existing.getName()).isEqualTo("原名字");
        verify(catRepository, never()).saveAndFlush(existing);

        assertBusiness(() -> service.delete(1L, 9L), ErrorCode.FORBIDDEN, "只能删除自己创建的猫咪档案");
        verify(catRepository, never()).delete(existing);
    }

    @Test
    void detailAndDeleteUseNotFoundForMissingCat() {
        when(catRepository.findById(404L)).thenReturn(Optional.empty());

        assertBusiness(() -> service.getDetail(404L), ErrorCode.NOT_FOUND, "猫咪档案不存在");
        assertBusiness(() -> service.delete(1L, 404L), ErrorCode.NOT_FOUND, "猫咪档案不存在");
    }

    @Test
    void createRejectsInvalidPathsAndBusinessFields() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        CatSaveRequest externalUrl = requestWithCover("https://evil.example/cat.png");
        assertBusiness(() -> service.create(1L, externalUrl), ErrorCode.BAD_REQUEST, "封面图片路径必须来自本系统图片上传接口");
        CatSaveRequest traversal = requestWithCover("/uploads/cats/../secret.png");
        assertBusiness(() -> service.create(1L, traversal), ErrorCode.BAD_REQUEST, "封面图片路径必须来自本系统图片上传接口");
        CatSaveRequest invalidEnum = new CatSaveRequest("橘子", "猫妖", "橘白", null, "亲人", "健康", 0, "在校",
                null, null, "/uploads/cats/cover.png", null, null);
        assertBusiness(() -> service.create(1L, invalidEnum), ErrorCode.BAD_REQUEST, "性别取值不合法");
        verify(catRepository, never()).saveAndFlush(any());
    }

    @Test
    void searchRejectsOutOfRangeOrUnknownFiltersEarly() {
        assertBusiness(() -> service.search(null, null, null, null, null, null, null, 0, 10),
                ErrorCode.BAD_REQUEST, "页码必须大于等于 1");
        assertBusiness(() -> service.search(null, null, null, null, null, null, null, 1, 51),
                ErrorCode.BAD_REQUEST, "每页条数必须在 1 到 50 之间");
        assertBusiness(() -> service.search(null, null, "失联", null, null, null, null, 1, 10),
                ErrorCode.BAD_REQUEST, "在校状态取值不合法");
        assertBusiness(() -> service.search(null, null, null, null, null, 2, null, 1, 10),
                ErrorCode.BAD_REQUEST, "绝育筛选取值只能为 0 或 1");
        verify(catRepository, never()).findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void imagePathWhitelistIsStrictAndAllowsUploadedUUIDNames() {
        assertThat(CatService.isValidImagePath("/uploads/cats/a1b2.png")).isTrue();
        assertThat(CatService.isValidImagePath("/uploads/cats/A_b-1.WEBP")).isFalse();
        assertThat(CatService.isValidImagePath("/uploads/cats/../a.png")).isFalse();
        assertThat(CatService.isValidImagePath("uploads/cats/a.png")).isFalse();
        assertThat(CatService.isValidImagePath("file:///etc/passwd")).isFalse();
        assertThat(CatService.isValidImagePath("/uploads/cats/a.gif")).isFalse();
    }

    private static CatSaveRequest validRequest() {
        return new CatSaveRequest("橘子", "母", "橘白", null, "亲人", "健康", 0, "在校",
                null, null, "/uploads/cats/cover.png", null, null);
    }

    private static CatSaveRequest requestWithCover(String cover) {
        return new CatSaveRequest("橘子", "母", "橘白", null, "亲人", "健康", 0, "在校",
                null, null, cover, null, null);
    }

    private static User user(long id) {
        User user = new User();
        user.setId(id);
        user.setNickname("同学" + id);
        return user;
    }

    private static Cat cat(long id, User owner) {
        Cat cat = new Cat();
        cat.setId(id);
        cat.setCreatedBy(owner);
        cat.setPhotos(new ArrayList<>());
        cat.setCreatedAt(LocalDateTime.now());
        cat.setUpdatedAt(LocalDateTime.now());
        return cat;
    }

    private static void assertBusiness(Runnable call, ErrorCode code, String message) {
        assertThatThrownBy(call::run).isInstanceOfSatisfying(BusinessException.class, ex -> {
            assertThat(ex.getErrorCode()).isEqualTo(code);
            assertThat(ex.getMessage()).isEqualTo(message);
        });
    }
}
