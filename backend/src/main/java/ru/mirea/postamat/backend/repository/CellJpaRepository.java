package ru.mirea.postamat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mirea.postamat.backend.entity.CellEntity;
import ru.mirea.postamat.backend.entity.enums.CellStatus;
import ru.mirea.postamat.backend.entity.enums.SizeType;

import java.util.List;
import java.util.Optional;

public interface CellJpaRepository extends JpaRepository<CellEntity, Integer> {
    List<CellEntity> findByLockerAddressContainingIgnoreCaseOrderByIdAsc(String address);
    List<CellEntity> findByCellNumberOrderByIdAsc(Integer cellNumber);
    List<CellEntity> findByStatusOrderByIdAsc(CellStatus status);
    List<CellEntity> findBySizeTypeOrderByIdAsc(SizeType size);
    List<CellEntity> findAllByOrderByLockerAddressAscCellNumberAsc();
    List<CellEntity> findAllByOrderByCellNumberAscLockerAddressAsc();

    @org.springframework.data.jpa.repository.Query(
            "SELECT DISTINCT c.lockerAddress FROM CellEntity c ORDER BY c.lockerAddress")
    List<String> findAllDistinctAddresses();

    Optional<CellEntity> findFirstByLockerAddressAndSizeTypeAndStatusOrderByCellNumberAsc(
            String lockerAddress, SizeType sizeType, CellStatus status);
}