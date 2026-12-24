package edu.nxu.miaoji.dto;

import java.math.BigDecimal;
import java.util.List;

/** 附近观猫点返回结构；逆地理失败时仅 currentAddress 为 null、addressResolved=false。 */
public record NearbySpotsResponse(String currentAddress, boolean addressResolved, List<NearbySpot> spots) {

    public record NearbySpot(Long id, String name, String address, BigDecimal longitude, BigDecimal latitude,
            Integer radiusM, String description, Long catCount, Long distanceMeters) {
    }
}
