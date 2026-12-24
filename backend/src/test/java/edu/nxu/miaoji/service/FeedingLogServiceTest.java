package edu.nxu.miaoji.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.dto.FeedingLogRequest;
import edu.nxu.miaoji.dto.FeedingLogView;
import edu.nxu.miaoji.entity.Cat;
import edu.nxu.miaoji.entity.FeedingLog;
import edu.nxu.miaoji.entity.User;
import edu.nxu.miaoji.repository.CatRepository;
import edu.nxu.miaoji.repository.FeedingLogRepository;
import edu.nxu.miaoji.repository.UserRepository;

class FeedingLogServiceTest {

    private FeedingLogRepository logRepository;
    private CatRepository catRepository;
    private UserRepository userRepository;
    private FeedingLogService service;

    @BeforeEach
    void setUp() {
        logRepository = mock(FeedingLogRepository.class);
        catRepository = mock(CatRepository.class);
        userRepository = mock(UserRepository.class);
        CatRepository catRepoForMapper = catRepository;
        CatService mapper = new CatService(catRepoForMapper, mock(edu.nxu.miaoji.repository.CatEditHistoryRepository.class),
                logRepository, mock(edu.nxu.miaoji.repository.SpotRepository.class), userRepository);
        service = new FeedingLogService(logRepository, catRepository, userRepository, mapper);
    }

    @Test
    void onlyOnCampusCatCanReceiveNewFeedingLog() {
        Cat cat = cat("毕业");
        when(catRepository.findById(5L)).thenReturn(Optional.of(cat));

        assertBusiness(() -> service.create(2L, new FeedingLogRequest(5L, "猫粮", null, null, LocalDateTime.now())),
                ErrorCode.CONFLICT, "该猫咪当前非在校状态，暂不能新增投喂");
        verify(logRepository, never()).saveAndFlush(any());
    }

    @Test
    void futureFedAtBeyondFiveMinutesIsRejected() {
        Cat cat = cat("在校");
        when(catRepository.findById(5L)).thenReturn(Optional.of(cat));

        assertBusiness(() -> service.create(2L, new FeedingLogRequest(5L, "猫粮", null, null,
                LocalDateTime.now().plusMinutes(6))), ErrorCode.BAD_REQUEST, "投喂时间不能晚于当前时间 5 分钟以上");
        verify(logRepository, never()).saveAndFlush(any());
    }

    @Test
    void validFeedingKeepsCurrentUserAndTrimmedContent() {
        Cat cat = cat("在校");
        User user = new User();
        user.setId(2L);
        user.setNickname("林同学");
        when(catRepository.findById(5L)).thenReturn(Optional.of(cat));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(logRepository.saveAndFlush(any(FeedingLog.class))).thenAnswer(invocation -> {
            FeedingLog value = invocation.getArgument(0);
            value.setId(31L);
            return value;
        });
        LocalDateTime fedAt = LocalDateTime.now().withNano(0).minusMinutes(1);

        FeedingLogView result = service.create(2L, new FeedingLogRequest(5L, " 猫条 ", " 吃得很开心 ", "  ", fedAt));

        assertThat(result.id()).isEqualTo(31L);
        assertThat(result.catId()).isEqualTo(5L);
        assertThat(result.catName()).isEqualTo("橘子");
        assertThat(result.user().id()).isEqualTo(2L);
        assertThat(result.foodType()).isEqualTo("猫条");
        assertThat(result.note()).isEqualTo("吃得很开心");
        assertThat(result.photoPath()).isNull();
        assertThat(result.fedAt()).isEqualTo(fedAt);
        assertThat(result.createdAt()).isNotNull();
    }

    @Test
    void invalidListArgumentsFailBeforeQuerying() {
        assertBusiness(() -> service.listByCat(null, 1, 10), ErrorCode.BAD_REQUEST, "请选择要查看的猫咪");
        when(catRepository.existsById(404L)).thenReturn(false);
        assertBusiness(() -> service.listByCat(404L, 1, 10), ErrorCode.NOT_FOUND, "猫咪档案不存在");
        assertBusiness(() -> service.listMine(1L, 1, 0), ErrorCode.BAD_REQUEST, "每页条数必须在 1 到 50 之间");
        verify(logRepository, never()).findByCatId(any(), any());
        verify(logRepository, never()).findByUserId(any(), any());
    }

    private static Cat cat(String lifeStatus) {
        Cat cat = new Cat();
        cat.setId(5L);
        cat.setName("橘子");
        cat.setLifeStatus(lifeStatus);
        cat.setPhotos(new java.util.ArrayList<>());
        return cat;
    }

    private static void assertBusiness(Runnable call, ErrorCode code, String message) {
        assertThatThrownBy(call::run).isInstanceOfSatisfying(BusinessException.class, ex -> {
            assertThat(ex.getErrorCode()).isEqualTo(code);
            assertThat(ex.getMessage()).isEqualTo(message);
        });
    }
}
