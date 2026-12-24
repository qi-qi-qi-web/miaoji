package edu.nxu.miaoji.controller;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.nxu.miaoji.common.Result;
import edu.nxu.miaoji.dto.NearbySpotsResponse;
import edu.nxu.miaoji.service.SpotService;

/** API-11：按坐标计算公开点距离并尝试逆地理，地址解析可降级但主数据不降级。 */
@RestController
@RequestMapping("/api/map")
public class MapController {

    private final SpotService spotService;

    public MapController(SpotService spotService) {
        this.spotService = spotService;
    }

    @GetMapping("/nearby")
    public Result<NearbySpotsResponse> nearby(@RequestParam BigDecimal longitude,
            @RequestParam BigDecimal latitude, @RequestParam(required = false) Integer limit) {
        return Result.ok(spotService.nearby(longitude, latitude, limit));
    }
}
