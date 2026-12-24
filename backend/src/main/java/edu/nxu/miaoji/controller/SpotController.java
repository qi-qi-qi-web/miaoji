package edu.nxu.miaoji.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.nxu.miaoji.common.Result;
import edu.nxu.miaoji.dto.SpotView;
import edu.nxu.miaoji.service.SpotService;

/** API-10：公开粗略观猫点只读列表。 */
@RestController
@RequestMapping("/api/spots")
public class SpotController {

    private final SpotService spotService;

    public SpotController(SpotService spotService) {
        this.spotService = spotService;
    }

    @GetMapping
    public Result<List<SpotView>> list() {
        return Result.ok(spotService.listPublic());
    }
}
