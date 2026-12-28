---
layout: default
title: 11_paging_search
---

# 11 페이징 및 검색 — 상세 강의노트

목차
- 페이징의 목적과 기본 개념
- 파라미터 설계(page, size, q 등)
- SQL에서의 offset/limit과 성능 고려
- 검색 연동(WHERE 절 동적 구성)
- UI/UX: 페이지 네비게이션 구성 방법
- 실습: DAO에 offset/limit 적용, JSP에서 네비게이션 표시

1) 페이징의 목적
- 대량 데이터 한 번에 모두 로드하는 것을 방지하고, 사용자에게 나누어 보여줘 응답성과 UX를 개선.

2) 파라미터 설계
- `page` (int): 현재 페이지(1 기반 권장)
- `size` (int): 페이지당 항목 수
- `q` (string): 검색어
- offset 계산: `offset = (page - 1) * size`

3) SQL 예제
- 기본 페이징 + 검색(MySQL) — 아래는 **직접 작성해볼 목표 형태의 예시**입니다. 제공된 `BoardMapper.xml`의 `selectList`는 현재 `ORDER BY id DESC LIMIT #{offset},#{limit}`만 있고 **WHERE/LIKE 검색 절은 없으므로**, 검색 기능은 이 예시를 참고해 직접 추가해야 합니다.
  ```sql
  SELECT * FROM board
  WHERE title LIKE CONCAT('%', #{q}, '%')
  ORDER BY id DESC
  LIMIT #{offset}, #{limit}
  ```
- `CONCAT`과 `LIMIT`는 MySQL 문법입니다. DB기초에서 배운 오라클의 `||`와 `OFFSET … FETCH`에 해당합니다. (→ [부록 — 다른 DB 로 넘어갈 때](../../../../../DB기초/부록_다른DB로_넘어가기.md))
- 성능 팁
  - OFFSET이 큰 경우 성능 저하가 있으므로 keyset pagination 고려(예: `WHERE id < 마지막으로_본_id ORDER BY id DESC LIMIT 10`. `ORDER BY`를 빼면 이어지는 글이 아니라 엉뚱한 글이 나옵니다)
  - 인덱스 설계: 정렬이나 `=`·범위 조건에 자주 쓰는 컬럼에 인덱스를 만듭니다(예: `created_at`). 단, **위 예시처럼 앞에 `%`가 붙은 `LIKE '%검색어%'`는 제목에 인덱스를 만들어도 쓰지 못합니다**(DB기초 ch10 §2.4). 글이 아주 많아져 검색이 느려지면 앞부분 일치(`LIKE '검색어%'`)로 바꾸거나 전문 검색(MySQL의 FULLTEXT 인덱스 등)을 검토합니다.

4) 검색과 페이징 연동
- 검색어가 있는 경우 전체 카운트(total)를 재계산해야 정확한 페이지 수를 산출.
- MyBatis 매퍼에서 `count` 쿼리와 `selectList` 쿼리를 분리해 구현. (참고: 현재 `BoardMapper.xml`에는 `selectCount` 같은 전체 건수 조회 쿼리가 **아직 없으므로**, 총 페이지 수 계산을 위해 `SELECT COUNT(*) FROM board [WHERE ...]` 형태의 count 매퍼를 **직접 추가**해야 합니다.)

5) UI/UX 권장사항
- 페이지 네비게이션: 이전/다음, 숫자 페이지, 첫/끝 이동 버튼 제공
- 현재 페이지 강조, 비활성 버튼 처리
- 검색어 보존: 검색 후에도 검색어 파라미터를 페이징 링크에 포함

6) 실습 지침
- `11_paging_demo.jsp`에서 `page`, `size`, `q` 파라미터를 조작해 결과 변화를 확인.
- 주의(데모의 한계): `11_paging_demo.jsp`는 `Integer.parseInt(pageStr)`를 try/catch 없이 사용하므로 `?page=abc`처럼 숫자가 아닌 값이 오면 `NumberFormatException`(500)이 납니다. `size`는 1~100으로 제한해 두었습니다. 제한이 없으면 `?size=0`일 때 `전체 건수 / 0`이 무한대가 되어 페이지 번호 출력이 끝나지 않습니다. 또 검색어 `q`를 이스케이프/URL 인코딩 없이 출력·링크에 넣어 반사형 XSS·링크 깨짐 소지가 있습니다. 실무에서는 파싱 방어 코드와 `<c:out>`/URL 인코딩을 적용하세요(`board_list.jsp`는 `<c:out>`으로 처리함).
- `BoardController` 및 DAO(selectList)에서 offset/limit을 적용해 페이징 목록을 반환하도록 구현.
- 추가: 전체 카운트 조회 후 총 페이지 수를 계산해 페이지 네비게이션 표시.

이 문서는 페이징과 검색을 실제 서비스에 적용할 때 필요한 개념, SQL, UI 고려사항을 포괄적으로 정리했습니다.
