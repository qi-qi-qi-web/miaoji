package edu.nxu.miaoji.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.dto.NearbySpotsResponse;
import edu.nxu.miaoji.dto.SpotView;
import edu.nxu.miaoji.entity.Spot;
import edu.nxu.miaoji.repository.SpotRepository;

/**
 * 公开观猫点与附近排序；距离基于公开粗略坐标，不代表猫咪实时位置。
 */
@Service
public class SpotService {

    private static final double EARTH_RADIUS_METERS = 6_371_000d;
    private final SpotRepository spotRepository;
    private final CatService catService;
    private final AmapService amapService;

    public SpotService(SpotRepository spotRepository, CatService catService, AmapService amapService) {
        this.spotRepository = spotRepository;
        this.catService = catService;
        this.amapService = amapService;
    }

    @Transactional(readOnly = true)
    public List<SpotView> listPublic() {
        return spotRepository.findAllByPublicVisibleOrderByIdAsc(true).stream().map(catService::toSpotView).toList();
    }

    @Transactional(readOnly = true)
    public NearbySpotsResponse nearby(BigDecimal longitude, BigDecimal latitude, Integer limitValue) {
        if (longitude == null || latitude == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请提供经度和纬度");
        }
        if (longitude.compareTo(BigDecimal.valueOf(-180)) < 0 || longitude.compareTo(BigDecimal.valueOf(180)) > 0
                || latitude.compareTo(BigDecimal.valueOf(-90)) < 0 || latitude.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "经度或纬度超出有效范围");
        }
        int limit = limitValue == null ? 5 : limitValue;
        if (limit < 1 || limit > 10) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "返回点位数必须在 1 到 10 之间");
        }
        double fromLon = longitude.doubleValue();
        double fromLat = latitude.doubleValue();
        List<Candidate> candidates = new ArrayList<>();
        for (Spot spot : spotRepository.findAllByPublicVisibleOrderByIdAsc(true)) {
            long distance = Math.round(haversineMeters(fromLon, fromLat, spot.getLongitude().doubleValue(),
                    spot.getLatitude().doubleValue()));
            SpotView view = catService.toSpotView(spot);
            candidates.add(new Candidate(view, distance));
        }
        candidates.sort(Comparator.comparingLong(Candidate::distance).thenComparing(item -> item.view().id()));
        List<NearbySpotsResponse.NearbySpot> spots = candidates.stream().limit(limit)
                .map(item -> {
                    SpotView view = item.view();
                    return new NearbySpotsResponse.NearbySpot(view.id(), view.name(), view.address(),
                            view.longitude(), view.latitude(), view.radiusM(), view.description(), view.catCount(),
                            item.distance());
                }).toList();
        String address = amapService.reverseGeocode(longitude, latitude).orElse(null);
        return new NearbySpotsResponse(address, address != null, spots);
    }

    static double haversineMeters(double lon1, double lat1, double lon2, double lat2) {
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);
        double sinLat = Math.sin(deltaLat / 2);
        double sinLon = Math.sin(deltaLon / 2);
        double a = sinLat * sinLat + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * sinLon * sinLon;
        double clamped = Math.min(1.0, Math.max(0.0, a));
        return 2 * EARTH_RADIUS_METERS * Math.atan2(Math.sqrt(clamped), Math.sqrt(1 - clamped));
    }

    private record Candidate(SpotView view, long distance) {
    }
}
