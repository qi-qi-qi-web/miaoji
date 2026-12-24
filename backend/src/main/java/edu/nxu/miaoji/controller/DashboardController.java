package edu.nxu.miaoji.controller;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.nxu.miaoji.common.PageResult;
import edu.nxu.miaoji.dto.CatSummary;
import edu.nxu.miaoji.dto.SpotView;
import edu.nxu.miaoji.entity.CatEnums;
import edu.nxu.miaoji.service.CatService;
import edu.nxu.miaoji.service.SpotService;

/**
 * F10：与 App 共用同一 MySQL 和查询 Service 的 Thymeleaf 只读看板，不提供任何写入口。
 */
@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CatService catService;
    private final SpotService spotService;

    public DashboardController(CatService catService, SpotService spotService) {
        this.catService = catService;
        this.spotService = spotService;
    }

    @GetMapping("/cats")
    public String cats(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String lifeStatus,
            @RequestParam(required = false) String spotId,
            @RequestParam(required = false) String page,
            @RequestParam(required = false) String size, Model model) {
        String safeKeyword = keyword == null ? null : keyword.trim();
        if (safeKeyword != null && (safeKeyword.isEmpty() || safeKeyword.length() > 50)) {
            safeKeyword = null;
        }
        String safeLife = validLifeStatus(lifeStatus);
        Long selectedSpot = positiveLong(spotId);
        int safePage = boundedInt(page, 1, 1, Integer.MAX_VALUE);
        int safeSize = boundedInt(size, 10, 1, 50);
        // 看板对非法筛选值宽容忽略，但底层仍调用与 REST 相同的业务查询与分页算法。
        PageResult<CatSummary> result = catService.search(safeKeyword, selectedSpot, safeLife, null, null, null,
                null, safePage, safeSize);
        List<SpotView> spots = spotService.listPublic();
        Map<Long, String> displayTimes = new LinkedHashMap<>();
        for (CatSummary cat : result.list()) {
            displayTimes.put(cat.id(), cat.updatedAt() == null ? "" : DISPLAY_TIME.format(cat.updatedAt()));
        }
        long onCampus = result.list().stream().filter(cat -> "在校".equals(cat.lifeStatus())).count();
        long needAttention = result.list().stream()
                .filter(cat -> "需观察".equals(cat.healthStatus()) || "治疗中".equals(cat.healthStatus())).count();
        int lastPage = (int) Math.max(1, result.pages());
        List<Integer> pageNumbers = new ArrayList<>();
        for (int i = Math.max(1, safePage - 2); i <= Math.min(lastPage, safePage + 2); i++) {
            pageNumbers.add(i);
        }
        model.addAttribute("cats", result.list());
        model.addAttribute("totalElements", result.total());
        model.addAttribute("page", safePage);
        model.addAttribute("size", safeSize);
        model.addAttribute("totalPages", result.pages());
        model.addAttribute("pageNumbers", pageNumbers);
        model.addAttribute("prevPage", Math.max(1, safePage - 1));
        model.addAttribute("nextPage", Math.min(lastPage, safePage + 1));
        model.addAttribute("keyword", safeKeyword == null ? "" : safeKeyword);
        model.addAttribute("lifeStatus", safeLife == null ? "" : safeLife);
        model.addAttribute("selectedSpotId", selectedSpot);
        model.addAttribute("spots", spots);
        model.addAttribute("lifeStatuses", CatEnums.LifeStatus.values());
        model.addAttribute("displayTimes", displayTimes);
        model.addAttribute("onCampusCount", onCampus);
        model.addAttribute("needAttentionCount", needAttention);
        return "dashboard/cats";
    }

    private static String validLifeStatus(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        CatEnums.LifeStatus found = CatEnums.LifeStatus.fromLabel(raw);
        return found == null ? null : found.label();
    }

    private static Long positiveLong(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            long value = Long.parseLong(raw.trim());
            return value > 0 ? value : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static int boundedInt(String raw, int fallback, int min, int max) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value >= min && value <= max ? value : fallback;
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
