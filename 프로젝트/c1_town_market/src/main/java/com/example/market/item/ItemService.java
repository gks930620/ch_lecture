package com.example.market.item;

import com.example.market.common.FileStore;
import com.example.market.item.dto.ItemCreateRequest;
import com.example.market.item.dto.ItemResponse;
import com.example.market.user.UserEntity;
import com.example.market.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 물품 서비스 — 등록, 목록(필터+검색+페이징), 상세, 수정, 상태 변경
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

    public static final int PAGE_SIZE = 8;  // 목록 한 페이지에 보여줄 물품 수

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final FileStore fileStore;

    /** 물품 등록 — 사진이 있으면 uploads/에 저장 후 파일명을 함께 저장 */
    @Transactional
    public Long create(ItemCreateRequest request, Long sellerId) {
        UserEntity seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        String imagePath = fileStore.save(request.getImage());
        ItemEntity saved = itemRepository.save(request.toEntity(seller, imagePath));
        return saved.getId();
    }

    /**
     * 물품 목록 — 카테고리 필터 + 제목 검색 + 페이징 (최신순)
     *
     * @param category 선택된 카테고리 (null이면 전체)
     * @param keyword  검색어 (null이면 전체)
     */
    public Page<ItemResponse> getItems(Category category, String keyword, int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by(Sort.Direction.DESC, "id"));
        String kw = (keyword == null) ? "" : keyword;  // Containing("")은 전체 매칭

        Page<ItemEntity> result = (category == null)
                ? itemRepository.findByTitleContaining(kw, pageable)
                : itemRepository.findByCategoryAndTitleContaining(category, kw, pageable);

        return result.map(ItemResponse::from);
    }

    /** 물품 상세 */
    public ItemResponse getItem(Long itemId) {
        return ItemResponse.from(findItem(itemId));
    }

    /** 내 판매 물품 목록 */
    public List<ItemResponse> getMyItems(Long sellerId) {
        return itemRepository.findBySellerIdOrderByIdDesc(sellerId)
                .stream()
                .map(ItemResponse::from)
                .toList();
    }

    /**
     * 상태 변경 (판매중 ↔ 예약중 ↔ 판매완료)
     * 스펙: 내 물품만 상태 변경 가능 — 본인 확인 후 처리
     */
    @Transactional
    public void changeStatus(Long itemId, ItemStatus status, Long userId) {
        ItemEntity item = findItem(itemId);
        if (!item.isSeller(userId)) {
            throw new IllegalStateException("내 물품만 상태를 변경할 수 있습니다.");
        }
        item.changeStatus(status);  // 영속 상태 엔티티 → 트랜잭션 커밋 시 UPDATE (더티 체킹)
    }

    /** 물품 수정 — 본인만 가능. 새 사진을 올린 경우에만 사진 교체 */
    @Transactional
    public void update(Long itemId, ItemCreateRequest request, Long userId) {
        ItemEntity item = findItem(itemId);
        if (!item.isSeller(userId)) {
            throw new IllegalStateException("내 물품만 수정할 수 있습니다.");
        }
        String newImagePath = fileStore.save(request.getImage());  // 사진 없으면 null → 기존 유지
        item.update(request.getTitle(), request.getPrice(), request.getDescription(),
                request.getCategory(), newImagePath);
    }

    private ItemEntity findItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 물품입니다. id=" + itemId));
    }
}
