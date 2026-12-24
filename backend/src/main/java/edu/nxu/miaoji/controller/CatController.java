package edu.nxu.miaoji.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.nxu.miaoji.common.PageResult;
import edu.nxu.miaoji.common.Result;
import edu.nxu.miaoji.config.AuthInterceptor;
import edu.nxu.miaoji.dto.CatDetail;
import edu.nxu.miaoji.dto.CatEditHistoryView;
import edu.nxu.miaoji.dto.CatSaveRequest;
import edu.nxu.miaoji.dto.CatSummary;
import edu.nxu.miaoji.service.CatService;

/** API-03～07、API-08：档案 CRUD、我的档案与协作编辑记录。 */
@RestController
@RequestMapping("/api/cats")
public class CatController {

    private final CatService catService;

    public CatController(CatService catService) {
        this.catService = catService;
    }

    @GetMapping
    public Result<PageResult<CatSummary>> list(@RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size, @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long spotId, @RequestParam(required = false) String lifeStatus,
            @RequestParam(required = false) String healthStatus, @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer sterilized, @RequestParam(required = false) String friendliness) {
        return Result.ok(catService.search(keyword, spotId, lifeStatus, healthStatus, gender, sterilized,
                friendliness, page, size));
    }

    @GetMapping("/mine")
    public Result<PageResult<CatSummary>> mine(@RequestAttribute(AuthInterceptor.REQUEST_ATTRIBUTE_USER_ID) Long userId,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return Result.ok(catService.listMine(userId, page, size));
    }

    @GetMapping("/{id}")
    public Result<CatDetail> detail(@PathVariable long id) {
        return Result.ok(catService.getDetail(id));
    }

    @GetMapping("/{id}/edit-history")
    public Result<PageResult<CatEditHistoryView>> editHistory(@PathVariable long id,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return Result.ok(catService.listEditHistory(id, page, size));
    }

    @PostMapping
    public Result<CatDetail> create(@RequestAttribute(AuthInterceptor.REQUEST_ATTRIBUTE_USER_ID) Long userId,
            @RequestBody CatSaveRequest request) {
        return Result.ok(catService.create(userId, request));
    }

    @PutMapping("/{id}")
    public Result<CatDetail> update(@RequestAttribute(AuthInterceptor.REQUEST_ATTRIBUTE_USER_ID) Long userId,
            @PathVariable long id, @RequestBody CatSaveRequest request) {
        return Result.ok(catService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute(AuthInterceptor.REQUEST_ATTRIBUTE_USER_ID) Long userId,
            @PathVariable long id) {
        catService.delete(userId, id);
        return Result.ok();
    }
}
