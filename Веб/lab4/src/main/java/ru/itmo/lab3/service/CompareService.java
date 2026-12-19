package ru.itmo.lab3.service;


import lombok.RequiredArgsConstructor;
import ru.itmo.lab3.entity.AreaVersion;
import ru.itmo.lab3.entity.ChangedPoint;
import ru.itmo.lab3.entity.Report;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class CompareService {

    private final AreaService areaService;

    public Report compare(long ownerId, AreaVersion versionA, AreaVersion versionB, double radius){

        Instant createdAt = Instant.now();
        List<ChangedPoint> changedPoints = new ArrayList<>();
        int hitInBothCount = 0;
        int missInBothCount = 0;
        int missToHitCount = 0;
        int hitToMissCount = 0;

        for(int x = -4; x <= 4; x++){
            for(int i = 1; i<= 21; i++){
                double y = (4 * i - 33) / 11.0;
                boolean hitA = areaService.isHit(x, y, radius, versionA);
                boolean hitB = areaService.isHit(x, y, radius, versionB);

                if (hitA && hitB) {
                    hitInBothCount++;
                } else if (!hitA && !hitB) {
                    missInBothCount++;
                } else {
                    changedPoints.add(new ChangedPoint(x, y, hitB));
                    if (hitB) {
                        missToHitCount++;
                    } else {
                        hitToMissCount++;
                    }
                }
            }

        }
        return new Report(ownerId, versionA, versionB, radius, createdAt, hitInBothCount,
                missInBothCount, missToHitCount, hitToMissCount, changedPoints);
    }


    public Statistics countStatistics(List<Report> reports){
        long totalPointCount = 0;
        long missToHitCount = 0;
        long hitToMissCount = 0;

        for (Report report : reports) {
            totalPointCount += report.getTotalPointCount();
            missToHitCount += report.getMissToHitCount();
            hitToMissCount += report.getHitToMissCount();
        }

        return new Statistics(totalPointCount, missToHitCount, hitToMissCount);
    }

    public record Statistics(long totalPointCount, long missToHitCount, long hitToMissCount){}

}
