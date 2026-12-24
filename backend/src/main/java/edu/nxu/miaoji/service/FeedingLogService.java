package edu.nxu.miaoji.service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.common.PageResult;
import edu.nxu.miaoji.dto.FeedingLogRequest;
import edu.nxu.miaoji.dto.FeedingLogView;
import edu.nxu.miaoji.entity.Cat;
import edu.nxu.miaoji.entity.CatEnums;
import edu.nxu.miaoji.entity.FeedingLog;
import edu.nxu.miaoji.entity.User;
import edu.nxu.miaoji.repository.CatRepository;
import edu.nxu.miaoji.repository.FeedingLogRepository;
import edu.nxu.miaoji.repository.UserRepository;

/**
 * 投喂小记：任意已登录用户可为在校猫咪新增，不能为毕业/休学/喵星档案新增。
 */
@Service
public class FeedingLogService {

    private final FeedingLogRepository feedingLogRepository;
    private final CatRepository catRepository;
    private final UserRepository userRepository;
    private final CatService catService;

    public FeedingLogService(FeedingLogRepository feedingLogRepository, CatRepository catRepository,
            UserRepository userRepository, CatService catService) {
        this.feedingLogRepository = feedingLogRepository;
        this.catRepository = catRepository;
        this.userRepository = userRepository;
        this.catService = catService;
    }

    @Transactional
    public FeedingLogView create(long userId, FeedingLogRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请求体不能为空");
        }
        if (request.catId() == null || request.catId() <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请选择要投喂的猫咪");
        }
        Cat cat = catRepository.findById(request.catId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "猫咪档案不存在"));
        if (!CatEnums.LifeStatus.ON_CAMPUS.label().equals(cat.getLifeStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "该猫咪当前非在校状态，暂不能新增投喂");
        }
        if (request.foodType() == null || request.foodType().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "投喂食物不能为空");
        }
        String foodType = request.foodType().trim();
        if (foodType.length() > 30) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "投喂食物长度不能超过 30 个字符");
        }
        String note = blankToNull(request.note());
        if (note != null && note.length() > 500) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "观察备注长度不能超过 500 个字符");
        }
        String photoPath = blankToNull(request.photoPath());
        if (photoPath != null && !CatService.isValidImagePath(photoPath)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "投喂图片路径必须来自本系统图片上传接口");
        }
        if (request.fedAt() == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请填写投喂时间");
        }
        LocalDateTime now = LocalDateTime.now();
        if (request.fedAt().isAfter(now.plusMinutes(5))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "投喂时间不能晚于当前时间 5 分钟以上");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在，请重新登录"));
        FeedingLog log = new FeedingLog();
        log.setCat(cat);
        log.setUser(user);
        log.setFoodType(foodType);
        log.setNote(note);
        log.setPhotoPath(photoPath);
        log.setFedAt(request.fedAt());
        log.setCreatedAt(now);
        feedingLogRepository.saveAndFlush(log);
        return catService.toFeedingView(log);
    }

    @Transactional(readOnly = true)
    public PageResult<FeedingLogView> listByCat(Long catId, Integer pageValue, Integer sizeValue) {
        if (catId == null || catId <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请选择要查看的猫咪");
        }
        if (!catRepository.existsById(catId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "猫咪档案不存在");
        }
        int page = page(pageValue);
        int size = size(sizeValue);
        PageRequest pageable = PageRequest.of(page - 1, size,
                Sort.by(Sort.Order.desc("fedAt"), Sort.Order.desc("id")));
        Page<FeedingLog> found = feedingLogRepository.findByCatId(catId, pageable);
        return new PageResult<>(found.getContent().stream().map(catService::toFeedingView)
                .collect(Collectors.toList()), found.getTotalElements(), page, size, found.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PageResult<FeedingLogView> listMine(long userId, Integer pageValue, Integer sizeValue) {
        int page = page(pageValue);
        int size = size(sizeValue);
        PageRequest pageable = PageRequest.of(page - 1, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<FeedingLog> found = feedingLogRepository.findByUserId(userId, pageable);
        return new PageResult<>(found.getContent().stream().map(catService::toFeedingView)
                .collect(Collectors.toList()), found.getTotalElements(), page, size, found.getTotalPages());
    }

    private static String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private static int page(Integer value) {
        int page = value == null ? 1 : value;
        if (page < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "页码必须大于等于 1");
        }
        return page;
    }

    private static int size(Integer value) {
        int size = value == null ? 10 : value;
        if (size < 1 || size > 50) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "每页条数必须在 1 到 50 之间");
        }
        return size;
    }
}
