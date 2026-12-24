package edu.nxu.miaoji.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.common.PageResult;
import edu.nxu.miaoji.dto.CatDetail;
import edu.nxu.miaoji.dto.CatEditHistoryView;
import edu.nxu.miaoji.dto.CatPhotoView;
import edu.nxu.miaoji.dto.CatSaveRequest;
import edu.nxu.miaoji.dto.CatSummary;
import edu.nxu.miaoji.dto.FeedingLogView;
import edu.nxu.miaoji.dto.SpotView;
import edu.nxu.miaoji.dto.UserBrief;
import edu.nxu.miaoji.entity.Cat;
import edu.nxu.miaoji.entity.CatEnums;
import edu.nxu.miaoji.entity.CatEditHistory;
import edu.nxu.miaoji.entity.CatPhoto;
import edu.nxu.miaoji.entity.FeedingLog;
import edu.nxu.miaoji.entity.Spot;
import edu.nxu.miaoji.entity.User;
import edu.nxu.miaoji.repository.CatRepository;
import edu.nxu.miaoji.repository.CatEditHistoryRepository;
import edu.nxu.miaoji.repository.FeedingLogRepository;
import edu.nxu.miaoji.repository.SpotRepository;
import edu.nxu.miaoji.repository.UserRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

/**
 * 猫咪档案的查询、协作编辑留痕与仅创建者可执行的级联删除。
 */
@Service
public class CatService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_PHOTO_COUNT = 20;

    private final CatRepository catRepository;
    private final CatEditHistoryRepository editHistoryRepository;
    private final FeedingLogRepository feedingLogRepository;
    private final SpotRepository spotRepository;
    private final UserRepository userRepository;

    public CatService(CatRepository catRepository, CatEditHistoryRepository editHistoryRepository,
            FeedingLogRepository feedingLogRepository,
            SpotRepository spotRepository, UserRepository userRepository) {
        this.catRepository = catRepository;
        this.editHistoryRepository = editHistoryRepository;
        this.feedingLogRepository = feedingLogRepository;
        this.spotRepository = spotRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResult<CatSummary> search(String keyword, Long spotId, String lifeStatus, String healthStatus,
            String gender, Integer sterilized, String friendliness, Integer pageValue, Integer sizeValue) {
        int page = validPage(pageValue);
        int size = validSize(sizeValue);
        String trimmedKeyword = keyword == null ? null : keyword.trim();
        if (trimmedKeyword != null && trimmedKeyword.length() > 50) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "关键词长度不能超过 50 个字符");
        }
        if (spotId != null && spotId <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "观猫点参数不正确");
        }
        if (sterilized != null && sterilized != 0 && sterilized != 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "绝育筛选取值只能为 0 或 1");
        }
        validateOptionalEnum(lifeStatus, "在校状态");
        validateOptionalEnum(healthStatus, "健康状况");
        validateOptionalEnum(gender, "性别");
        validateOptionalEnum(friendliness, "亲人性");

        Specification<Cat> specification = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (trimmedKeyword != null && !trimmedKeyword.isEmpty()) {
                String escaped = escapeLike(trimmedKeyword);
                String pattern = "%" + escaped + "%";
                predicates.add(builder.or(builder.like(root.get("name"), pattern, '\\'),
                        builder.like(root.get("coatColor"), pattern, '\\')));
            }
            if (spotId != null) {
                Join<Cat, Spot> spotJoin = root.join("spot", JoinType.INNER);
                predicates.add(builder.equal(spotJoin.get("id"), spotId));
                predicates.add(builder.equal(spotJoin.get("publicVisible"), true));
            }
            if (isNotBlank(lifeStatus)) {
                predicates.add(builder.equal(root.get("lifeStatus"), lifeStatus.trim()));
            }
            if (isNotBlank(healthStatus)) {
                predicates.add(builder.equal(root.get("healthStatus"), healthStatus.trim()));
            }
            if (isNotBlank(gender)) {
                predicates.add(builder.equal(root.get("gender"), gender.trim()));
            }
            if (isNotBlank(friendliness)) {
                predicates.add(builder.equal(root.get("friendliness"), friendliness.trim()));
            }
            if (sterilized != null) {
                predicates.add(builder.equal(root.get("sterilized"), sterilized == 1));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return queryPage(specification, page, size, Sort.by(Sort.Order.desc("updatedAt"), Sort.Order.desc("id")));
    }

    @Transactional(readOnly = true)
    public PageResult<CatSummary> listMine(long userId, Integer pageValue, Integer sizeValue) {
        int page = validPage(pageValue);
        int size = validSize(sizeValue);
        Specification<Cat> specification = (root, query, builder) -> builder.equal(root.get("createdBy").get("id"), userId);
        return queryPage(specification, page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
    }

    private PageResult<CatSummary> queryPage(Specification<Cat> specification, int page, int size, Sort sort) {
        Page<Cat> found = catRepository.findAll(specification, PageRequest.of(page - 1, size, sort));
        List<CatSummary> list = found.getContent().stream().map(this::toSummary).collect(Collectors.toList());
        return new PageResult<>(list, found.getTotalElements(), page, size, found.getTotalPages());
    }

    @Transactional(readOnly = true)
    public CatDetail getDetail(long id) {
        return toDetail(findCat(id));
    }

    @Transactional(readOnly = true)
    public List<FeedingLogView> recentFeedings(Cat cat) {
        return feedingLogRepository.findTop3ByCatIdOrderByFedAtDescIdDesc(cat.getId()).stream()
                .map(this::toFeedingView).collect(Collectors.toList());
    }

    @Transactional
    public CatDetail create(long userId, CatSaveRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请求体不能为空");
        }
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在，请重新登录"));
        ValidatedCat values = validate(request);
        LocalDateTime now = LocalDateTime.now();
        Cat cat = new Cat();
        cat.setCreatedBy(owner);
        cat.setCreatedAt(now);
        applyValues(cat, values);
        cat.setUpdatedAt(now);
        catRepository.saveAndFlush(cat);
        replacePhotos(cat, values);
        catRepository.saveAndFlush(cat);
        return toDetail(cat);
    }

    @Transactional
    public CatDetail update(long userId, long catId, CatSaveRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请求体不能为空");
        }
        Cat cat = findCat(catId);
        User editor = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在，请重新登录"));
        ValidatedCat values = validate(request);
        List<String> changedFields = new ArrayList<>();
        List<String> lines = new ArrayList<>();
        diffChanged(changedFields, lines, "名字", cat.getName(), values.name);
        diffChanged(changedFields, lines, "性别", cat.getGender(), values.gender);
        diffChanged(changedFields, lines, "毛色", cat.getCoatColor(), values.coatColor);
        diffChanged(changedFields, lines, "性格关键词", cat.getPersonality(), values.personality);
        diffChanged(changedFields, lines, "亲人性", cat.getFriendliness(), values.friendliness);
        diffChanged(changedFields, lines, "健康状况", cat.getHealthStatus(), values.healthStatus);
        diffChanged(changedFields, lines, "绝育", Boolean.TRUE.equals(cat.getSterilized()) ? "是" : "否",
                values.sterilized == 1 ? "是" : "否");
        diffChanged(changedFields, lines, "在校状态", cat.getLifeStatus(), values.lifeStatus);
        diffChanged(changedFields, lines, "关系备注", cat.getRelationshipNote(), values.relationshipNote);
        diffChanged(changedFields, lines, "它的故事", cat.getStory(), values.story);
        diffChanged(changedFields, lines, "封面", cat.getCoverPath(), values.coverPath);
        Spot previousSpot = cat.getSpot();
        diffChanged(changedFields, lines, "公开观猫点",
                previousSpot == null ? "不在地图展示" : (previousSpot.getId() + " · " + previousSpot.getName()),
                values.spot == null ? "不在地图展示" : (values.spot.getId() + " · " + values.spot.getName()));
        String previousPhotos = cat.getPhotos().stream()
                .filter(photo -> !photo.getPath().equals(cat.getCoverPath()))
                .sorted(Comparator.comparing(CatPhoto::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(CatPhoto::getId, Comparator.nullsLast(Long::compareTo)))
                .map(CatPhoto::getPath).collect(Collectors.joining("、"));
        String nextPhotos = String.join("、", values.photoPaths);
        diffChanged(changedFields, lines, "相册", previousPhotos, nextPhotos);
        CatEditHistory history = new CatEditHistory();
        history.setCat(cat);
        history.setEditor(editor);
        history.setEditedAt(LocalDateTime.now());
        history.setChangedFields(changedFields.isEmpty() ? "未修改字段" : String.join("、", changedFields));
        history.setChangeDetail(changedFields.isEmpty()
                ? "本次提交未改变档案字段（仅刷新了保存时间）" : String.join("\n", lines));
        applyValues(cat, values);
        replacePhotos(cat, values);
        cat.setUpdatedAt(history.getEditedAt());
        catRepository.saveAndFlush(cat);
        editHistoryRepository.saveAndFlush(history);
        return toDetail(cat);
    }

    @Transactional(readOnly = true)
    public PageResult<CatEditHistoryView> listEditHistory(long catId, Integer pageValue, Integer sizeValue) {
        int page = validPage(pageValue);
        int size = validSize(sizeValue);
        findCat(catId);
        Page<CatEditHistory> found = editHistoryRepository.findByCatId(catId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Order.desc("editedAt"), Sort.Order.desc("id"))));
        List<CatEditHistoryView> list = found.getContent().stream().map(history ->
                new CatEditHistoryView(history.getId(), toBrief(history.getEditor()), history.getEditedAt(),
                        history.getChangedFields(), history.getChangeDetail())).collect(Collectors.toList());
        return new PageResult<>(list, found.getTotalElements(), page, size, found.getTotalPages());
    }

    private static void diffChanged(List<String> fields, List<String> lines, String label,
            String before, String after) {
        String left = before == null ? "" : before.trim();
        String right = after == null ? "" : after.trim();
        if (!left.equals(right)) {
            fields.add(label);
            lines.add(label + "：「" + abbreviate(left) + "」→「" + abbreviate(right) + "」");
        }
    }

    private static String abbreviate(String value) {
        if (value.isEmpty()) {
            return "未填写";
        }
        return value.length() <= 100 ? value : value.substring(0, 99) + "…";
    }

    @Transactional
    public void delete(long userId, long catId) {
        Cat cat = findCat(catId);
        if (cat.getCreatedBy() == null || cat.getCreatedBy().getId() != userId) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只能删除自己创建的猫咪档案");
        }
        catRepository.delete(cat);
        catRepository.flush();
    }

    private Cat findCat(long id) {
        return catRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "猫咪档案不存在"));
    }

    private void applyValues(Cat cat, ValidatedCat values) {
        cat.setName(values.name);
        cat.setGender(values.gender);
        cat.setCoatColor(values.coatColor);
        cat.setPersonality(values.personality);
        cat.setFriendliness(values.friendliness);
        cat.setHealthStatus(values.healthStatus);
        cat.setSterilized(values.sterilized == 1);
        cat.setLifeStatus(values.lifeStatus);
        cat.setRelationshipNote(values.relationshipNote);
        cat.setStory(values.story);
        cat.setCoverPath(values.coverPath);
        cat.setSpot(values.spot);
    }

    private void replacePhotos(Cat cat, ValidatedCat values) {
        // 更新时 photoPaths 为完整相册快照：旧行由 orphanRemoval 删除，再按传入顺序重建。
        cat.getPhotos().clear();
        catRepository.flush();
        for (int index = 0; index < values.photoPaths.size(); index++) {
            CatPhoto photo = new CatPhoto();
            photo.setCat(cat);
            photo.setPath(values.photoPaths.get(index));
            photo.setCaption(null);
            photo.setSortOrder(index);
            photo.setCreatedAt(LocalDateTime.now());
            cat.getPhotos().add(photo);
        }
    }

    private ValidatedCat validate(CatSaveRequest request) {
        String name = required(request.name(), "名字", 30);
        CatEnums.Gender gender = CatEnums.Gender.fromLabel(request.gender());
        if (gender == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "性别取值不合法");
        }
        String coatColor = required(request.coatColor(), "毛色", 50);
        String personality = optional(request.personality(), "性格关键词", 255);
        CatEnums.Friendliness friendliness = CatEnums.Friendliness.fromLabel(request.friendliness());
        if (friendliness == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "亲人性取值不合法");
        }
        CatEnums.HealthStatus health = CatEnums.HealthStatus.fromLabel(request.healthStatus());
        if (health == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "健康状况取值不合法");
        }
        if (request.sterilized() == null || (request.sterilized() != 0 && request.sterilized() != 1)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "绝育取值只能为 0 或 1");
        }
        CatEnums.LifeStatus life = CatEnums.LifeStatus.fromLabel(request.lifeStatus());
        if (life == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "在校状态取值不合法");
        }
        String relationshipNote = optional(request.relationshipNote(), "关系备注", 500);
        String story = optional(request.story(), "它的故事", 5000);
        String coverPath = required(request.coverPath(), "封面图片", 255);
        validateImagePath(coverPath, "封面图片路径");

        List<String> photoPaths = new ArrayList<>();
        if (request.photoPaths() != null) {
            if (request.photoPaths().size() > MAX_PHOTO_COUNT) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "相册图片不能超过 20 张");
            }
            Set<String> unique = new LinkedHashSet<>();
            for (String raw : request.photoPaths()) {
                if (raw == null || raw.isBlank()) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "相册图片路径不能为空");
                }
                String path = raw.trim();
                validateImagePath(path, "相册图片路径");
                if (!path.equals(coverPath)) {
                    unique.add(path);
                }
            }
            photoPaths.addAll(unique);
        }

        Spot spot = null;
        if (request.spotId() != null) {
            if (request.spotId() <= 0) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "观猫点参数不正确");
            }
            spot = spotRepository.findByIdAndPublicVisible(request.spotId(), true)
                    .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "公开观猫点不存在或不可用"));
        }
        return new ValidatedCat(name, gender.label(), coatColor, personality, friendliness.label(),
                health.label(), request.sterilized(), life.label(), relationshipNote, story, coverPath,
                photoPaths, spot);
    }

    /** 只接受 API-09 产出的站内相对路径，不把外部 URL、盘符或父目录写入数据库。 */
    public static boolean isValidImagePath(String value) {
        if (value == null) {
            return false;
        }
        return value.matches("^/uploads/cats/[A-Za-z0-9][A-Za-z0-9_-]{0,80}\\.(jpg|jpeg|png|webp)$");
    }

    private static void validateImagePath(String value, String label) {
        if (!isValidImagePath(value)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, label + "必须来自本系统图片上传接口");
        }
    }

    public CatSummary toSummary(Cat cat) {
        Spot spot = visibleSpot(cat.getSpot());
        return new CatSummary(cat.getId(), cat.getName(), cat.getGender(), cat.getCoatColor(),
                cat.getFriendliness(), cat.getHealthStatus(), Boolean.TRUE.equals(cat.getSterilized()) ? 1 : 0, cat.getLifeStatus(),
                cat.getCoverPath(), spot == null ? null : spot.getId(), spot == null ? null : spot.getName(),
                toBrief(cat.getCreatedBy()), cat.getUpdatedAt());
    }

    public CatDetail toDetail(Cat cat) {
        Spot spot = visibleSpot(cat.getSpot());
        SpotView spotView = spot == null ? null : toSpotView(spot);
        List<CatPhotoView> photos = cat.getPhotos().stream()
                .filter(photo -> !photo.getPath().equals(cat.getCoverPath()))
                .sorted(Comparator.comparing(CatPhoto::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(CatPhoto::getId, Comparator.nullsLast(Long::compareTo)))
                .map(photo -> new CatPhotoView(photo.getId(), photo.getPath(), photo.getCaption(),
                        photo.getSortOrder(), photo.getCreatedAt()))
                .collect(Collectors.toList());
        List<FeedingLogView> recent = cat.getId() == null ? List.of() : recentFeedings(cat);
        return new CatDetail(cat.getId(), cat.getName(), cat.getGender(), cat.getCoatColor(),
                cat.getFriendliness(), cat.getHealthStatus(), Boolean.TRUE.equals(cat.getSterilized()) ? 1 : 0, cat.getLifeStatus(),
                cat.getCoverPath(), spot == null ? null : spot.getId(), spot == null ? null : spot.getName(),
                toBrief(cat.getCreatedBy()), cat.getUpdatedAt(), cat.getPersonality(),
                cat.getRelationshipNote(), cat.getStory(), spotView, photos, recent, cat.getCreatedAt());
    }

    public SpotView toSpotView(Spot spot) {
        long count = catRepository.countBySpotIdAndLifeStatus(spot.getId(), CatEnums.LifeStatus.ON_CAMPUS.label());
        return new SpotView(spot.getId(), spot.getName(), spot.getAddress(), spot.getLongitude(),
                spot.getLatitude(), spot.getRadiusM(), spot.getDescription(), count);
    }

    public FeedingLogView toFeedingView(FeedingLog log) {
        return new FeedingLogView(log.getId(), log.getCat().getId(), log.getCat().getName(),
                toBrief(log.getUser()), log.getFoodType(), log.getNote(), log.getPhotoPath(),
                log.getFedAt(), log.getCreatedAt());
    }

    private static Spot visibleSpot(Spot spot) {
        return spot != null && Boolean.TRUE.equals(spot.getPublicVisible()) ? spot : null;
    }

    public static UserBrief toBrief(User user) {
        return new UserBrief(user.getId(), user.getNickname());
    }

    private static String required(String value, String label, int max) {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, label + "不能为空");
        }
        String trimmed = value.trim();
        if (trimmed.length() > max) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, label + "长度不能超过 " + max + " 个字符");
        }
        return trimmed;
    }

    private static String optional(String value, String label, int max) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > max) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, label + "长度不能超过 " + max + " 个字符");
        }
        return trimmed;
    }

    private static void validateOptionalEnum(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        String candidate = value.trim();
        boolean valid = "在校状态".equals(label) ? CatEnums.LifeStatus.fromLabel(candidate) != null
                : "健康状况".equals(label) ? CatEnums.HealthStatus.fromLabel(candidate) != null
                : "性别".equals(label) ? CatEnums.Gender.fromLabel(candidate) != null
                : CatEnums.Friendliness.fromLabel(candidate) != null;
        if (!valid) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, label + "取值不合法");
        }
    }

    private static int validPage(Integer value) {
        int page = value == null ? 1 : value;
        if (page < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "页码必须大于等于 1");
        }
        return page;
    }

    private static int validSize(Integer value) {
        int size = value == null ? 10 : value;
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "每页条数必须在 1 到 50 之间");
        }
        return size;
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static final class ValidatedCat {
        private final String name;
        private final String gender;
        private final String coatColor;
        private final String personality;
        private final String friendliness;
        private final String healthStatus;
        private final Integer sterilized;
        private final String lifeStatus;
        private final String relationshipNote;
        private final String story;
        private final String coverPath;
        private final List<String> photoPaths;
        private final Spot spot;

        private ValidatedCat(String name, String gender, String coatColor, String personality,
                String friendliness, String healthStatus, Integer sterilized, String lifeStatus,
                String relationshipNote, String story, String coverPath, List<String> photoPaths, Spot spot) {
            this.name = name;
            this.gender = gender;
            this.coatColor = coatColor;
            this.personality = personality;
            this.friendliness = friendliness;
            this.healthStatus = healthStatus;
            this.sterilized = sterilized;
            this.lifeStatus = lifeStatus;
            this.relationshipNote = relationshipNote;
            this.story = story;
            this.coverPath = coverPath;
            this.photoPaths = photoPaths;
            this.spot = spot;
        }
    }
}
