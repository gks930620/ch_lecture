package com.example.market.item;

import com.example.market.item.dto.ItemCreateRequest;
import com.example.market.item.dto.ItemResponse;
import com.example.market.user.CustomUserAccount;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * 물품 SSR 컨트롤러
 *
 * GET  /            → 목록으로 redirect
 * GET  /items       → 목록 (카테고리 필터 + 제목 검색 + 페이징)
 * GET  /items/new   → 등록 폼 (로그인 필수)
 * POST /items/new   → 등록 처리
 * GET  /items/{id}  → 상세
 * GET  /items/my    → 내 판매 물품 관리 (로그인 필수)
 * POST /items/{id}/status → 상태 변경 (본인만)
 * GET/POST /items/{id}/edit → 수정 (본인만)
 */
@Controller
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping("/")
    public String home() {
        return "redirect:/items";
    }

    /** 물품 목록 */
    @GetMapping("/items")
    public String list(@RequestParam(required = false) Category category,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<ItemResponse> items = itemService.getItems(category, keyword, page);
        model.addAttribute("items", items);
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categories", Category.values());  // 필터 탭 렌더링용
        return "item/list";
    }

    /** 등록 폼 */
    @GetMapping("/items/new")
    public String createForm(Model model) {
        model.addAttribute("item", new ItemCreateRequest());
        model.addAttribute("categories", Category.values());
        return "item/form";
    }

    /** 등록 처리 */
    @PostMapping("/items/new")
    public String create(@Valid @ModelAttribute("item") ItemCreateRequest request,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal CustomUserAccount user,
                         Model model) {
        if (bindingResult.hasErrors()) {
            // 검증 실패 → 입력값·에러 메시지를 유지한 채 폼으로 되돌아감
            model.addAttribute("categories", Category.values());
            return "item/form";
        }
        Long itemId = itemService.create(request, user.getId());
        return "redirect:/items/" + itemId;
    }

    /** 상세 */
    @GetMapping("/items/{itemId}")
    public String detail(@PathVariable Long itemId,
                         @AuthenticationPrincipal CustomUserAccount user,
                         Model model) {
        ItemResponse item = itemService.getItem(itemId);
        model.addAttribute("item", item);
        // 로그인한 본인 물품인지 — 화면에서 수정/상태변경 버튼 표시 여부 결정
        boolean isOwner = (user != null) && item.getSellerId().equals(user.getId());
        model.addAttribute("isOwner", isOwner);
        model.addAttribute("statuses", ItemStatus.values());
        return "item/detail";
    }

    /** 내 판매 물품 관리 */
    @GetMapping("/items/my")
    public String myItems(@AuthenticationPrincipal CustomUserAccount user, Model model) {
        model.addAttribute("items", itemService.getMyItems(user.getId()));
        model.addAttribute("statuses", ItemStatus.values());
        return "item/my";
    }

    /** 상태 변경 — 본인 확인은 Service에서 (버튼을 숨겨도 서버에서 막아야 안전) */
    @PostMapping("/items/{itemId}/status")
    public String changeStatus(@PathVariable Long itemId,
                               @RequestParam ItemStatus status,
                               @AuthenticationPrincipal CustomUserAccount user,
                               @RequestParam(defaultValue = "false") boolean fromDetail) {
        itemService.changeStatus(itemId, status, user.getId());
        // 사용자 입력(URL 문자열)을 그대로 redirect에 쓰면 안 된다 — 외부 피싱 사이트로 보내는 오픈 리다이렉트가 된다
        // 그래서 boolean으로 "상세에서 왔는지"만 받고, 이동할 URL은 서버가 정한다
        if (fromDetail) {
            return "redirect:/items/" + itemId;
        }
        return "redirect:/items/my";
    }

    /** 수정 폼 — 기존 값 채워서 등록 폼 재사용 */
    @GetMapping("/items/{itemId}/edit")
    public String editForm(@PathVariable Long itemId,
                           @AuthenticationPrincipal CustomUserAccount user,
                           Model model) {
        ItemResponse item = itemService.getItem(itemId);
        if (!item.getSellerId().equals(user.getId())) {
            throw new IllegalStateException("내 물품만 수정할 수 있습니다.");
        }
        ItemCreateRequest form = new ItemCreateRequest(
                item.getTitle(), item.getPrice(), item.getDescription(), item.getCategory(), null);
        model.addAttribute("item", form);
        model.addAttribute("categories", Category.values());
        model.addAttribute("editItemId", itemId);  // 폼 템플릿이 수정 모드임을 판단하는 값
        return "item/form";
    }

    /** 수정 처리 */
    @PostMapping("/items/{itemId}/edit")
    public String edit(@PathVariable Long itemId,
                       @Valid @ModelAttribute("item") ItemCreateRequest request,
                       BindingResult bindingResult,
                       @AuthenticationPrincipal CustomUserAccount user,
                       Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("editItemId", itemId);
            return "item/form";
        }
        itemService.update(itemId, request, user.getId());
        return "redirect:/items/" + itemId;
    }
}
