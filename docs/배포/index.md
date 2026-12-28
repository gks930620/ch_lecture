---
layout: default
title: 배포
description: 내 컴퓨터에서만 돌던 Spring 프로젝트를 인터넷에 올리면 무슨 일이 일어나는지 배웁니다
---

# 배포

지금까지 만든 프로젝트는 `localhost:8080`, 즉 **내 컴퓨터에서만** 열립니다.
이 강의는 그 프로젝트를 누구나 접속할 수 있는 주소로 올리려면 **무엇이 필요하고 왜 필요한지**를 설명합니다.

예제 프로젝트는 [`spring_csr_final`](../spring_csr_final/)이고, 배포할 곳은 **Railway**입니다.
실제로 올리지 않고 읽기만 해도 흐름을 이해할 수 있게 썼습니다.

## 챕터 목록

- [ch1 배포란 무엇인가](ch1_배포란_무엇인가.md) — 로컬과 운영의 차이, jar·Docker·클라우드의 역할, 환경변수
- [ch2 Railway로 배포한다면](ch2_Railway로_배포한다면.md) — Railway 하나로 끝내는 가장 간단한 구성, 단계별 이유, 자주 막히는 문제

## 이 강의를 마치면

- "배포"가 실제로 어떤 작업들의 묶음인지 설명할 수 있습니다.
- 로컬에서는 되는데 배포하면 안 되는 대표적인 이유 네 가지를 압니다.
- `application-prod.yml`과 환경변수가 왜 따로 있는지 압니다.

## 더 깊이 들어가려면

`spring_csr_final` 강의에 상세 문서가 있습니다. 위 두 챕터를 읽은 뒤에 보면 됩니다.

- [Docker 가이드](../spring_csr_final/배포/1.DOCKER_GUIDE.md) — Dockerfile 한 줄씩 설명, 로컬에서 Docker로 실행하기
- [Docker 로컬 문제 해결](../spring_csr_final/배포/1-1.Docker_로컬_문제_해결_가이드.md)
- [Railway 배포 가이드 (소셜 로그인·Supabase 포함)](../spring_csr_final/배포/2.RAILWAY_배포_가이드.md)

HTML만 있는 정적 사이트를 올리는 방법은 [GitHub 정적사이트 만들기](../github_pages/)에서 다룹니다.
