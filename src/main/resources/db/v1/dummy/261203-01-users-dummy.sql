-- 기존 데이터를 모두 삭제한 뒤 입력 (외래키 때문에 참조하는 테이블부터 삭제)
DELETE FROM `likes`;
DELETE FROM `comments`;
DELETE FROM `posts`;
DELETE FROM `users`;
INSERT INTO `users` (`id`, `created_at`, `deleted_at`, `email`, `nickname`, `password`, `profile`, `provider`, `refresh_token`, `role`, `updated_at`, `is_withdraw`)
VALUES
(1, '2026-05-17 13:18:52', NULL, 'test@test.com', '테스트', '$2a$10$I06qxLyBGGhhK0dY046lg.z5FCqYrxXCJmMGs/HSpc9v1mST3eVQO', 'https://minio.api.meerkat.p-e.kr/meerkat/users/profiles/cat.jpg', 'NONE', NULL, 'SUPER', '2026-07-19 16:54:30', false),
(2, '2026-05-25 17:57:32', NULL, 'test2@test.com', 'test2', '$2a$10$/OUiI.AQKq1/6T2Jjj6v.OVHMwcUPNbTBmeWIAvK4JZ9u78VGVqUa', 'https://minio.api.meerkat.p-e.kr/meerkat/users/profiles/choco.jpg', 'NONE', NULL, 'NORMAL', '2026-07-19 16:54:39', false);