package edu.nxu.miaoji.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.nxu.miaoji.common.PageResult;
import edu.nxu.miaoji.common.Result;
import edu.nxu.miaoji.config.AuthInterceptor;
import edu.nxu.miaoji.dto.FeedingLogRequest;
import edu.nxu.miaoji.dto.FeedingLogView;
import edu.nxu.miaoji.service.FeedingLogService;

/** API-12～14：投喂小记的新增、某猫历史与我的投喂。 */
@RestController
@RequestMapping("/api/feeding-logs")
public class FeedingLogController {

    private final FeedingLogService feedingLogService;

    public FeedingLogController(FeedingLogService feedingLogService) {
        this.feedingLogService = feedingLogService;
    }

    @PostMapping
    public Result<FeedingLogView> create(
            @RequestAttribute(AuthInterceptor.REQUEST_ATTRIBUTE_USER_ID) Long userId,
            @RequestBody FeedingLogRequest request) {
        return Result.ok(feedingLogService.create(userId, request));
    }

    @GetMapping
    public Result<PageResult<FeedingLogView>> list(@RequestParam Long catId,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return Result.ok(feedingLogService.listByCat(catId, page, size));
    }

    @GetMapping("/mine")
    public Result<PageResult<FeedingLogView>> mine(
            @RequestAttribute(AuthInterceptor.REQUEST_ATTRIBUTE_USER_ID) Long userId,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return Result.ok(feedingLogService.listMine(userId, page, size));
    }
}
