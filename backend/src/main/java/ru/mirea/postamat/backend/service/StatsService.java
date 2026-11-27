package ru.mirea.postamat.backend.service;

import org.springframework.stereotype.Service;
import ru.mirea.postamat.backend.entity.CellEntity;
import ru.mirea.postamat.backend.entity.ParcelEntity;
import ru.mirea.postamat.backend.entity.enums.CellStatus;
import ru.mirea.postamat.backend.entity.enums.ParcelStatus;
import ru.mirea.postamat.backend.entity.enums.SizeType;
import ru.mirea.postamat.backend.repository.CellJpaRepository;
import ru.mirea.postamat.backend.repository.ParcelJpaRepository;
import ru.mirea.postamat.backend.repository.UserJpaRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatsService {
    private final UserJpaRepository users;
    private final CellJpaRepository cells;
    private final ParcelJpaRepository parcels;

    public StatsService(UserJpaRepository users, CellJpaRepository cells, ParcelJpaRepository parcels) {
        this.users = users; this.cells = cells; this.parcels = parcels;
    }

    public Map<String, Object> buildReport() {
        List<CellEntity> cellList = cells.findAll();
        List<ParcelEntity> parcelList = parcels.findAll();

        long total = cellList.size();
        long free = cellList.stream().filter(c -> c.getStatus() == CellStatus.FREE).count();
        long occupied = cellList.stream().filter(c -> c.getStatus() == CellStatus.OCCUPIED).count();
        long broken = cellList.stream().filter(c -> c.getStatus() == CellStatus.NOT_WORKING).count();
        double occupancy = total == 0 ? 0 : 100.0 * occupied / total;

        Map<String, Long> byAddress = cellList.stream()
                .collect(Collectors.groupingBy(CellEntity::getLockerAddress, Collectors.counting()));
        Map<SizeType, Long> bySize = cellList.stream()
                .collect(Collectors.groupingBy(CellEntity::getSizeType, Collectors.counting()));

        long waiting = parcelList.stream().filter(p -> p.getStatus() == ParcelStatus.WAITING).count();
        long picked  = parcelList.stream().filter(p -> p.getStatus() == ParcelStatus.PICKED_UP).count();

        return Map.of(
                "users", users.count(),
                "cellsTotal", total,
                "cellsFree", free,
                "cellsOccupied", occupied,
                "cellsBroken", broken,
                "occupancyPercent", occupancy,
                "byAddress", byAddress,
                "bySize", bySize,
                "parcelsWaiting", waiting,
                "parcelsPickedUp", picked
        );
    }
}