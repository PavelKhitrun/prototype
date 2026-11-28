--liquibase formatted sql

--changeset pkhitrun:1
create table user_list
(
    id     bigserial primary key,
    name   varchar(255) NOT NULL,
    role   varchar(255) NOT NULL,
    email  varchar(255) NOT NULL,
    phone  varchar(255) NOT NULL,
    inn VARCHAR(12),
    kpp VARCHAR(9),
    legal_address TEXT,
    login  varchar(255) NOT NULL,
    pass   varchar(255) NOT NULL,
    onec_guid VARCHAR(36)
);

create table part_list
(
    id       bigserial primary key,
    article  varchar(255) NOT NULL,
    name     varchar(255) NOT NULL,
    price    numeric      NOT NULL,
    stock_status    VARCHAR(12)
);

create table equipment_list
(
    id    bigserial primary key,
    name  varchar(255) NOT NULL,
    image varchar(255),
    description varchar(255),
    parent_id bigint,
    sort_order INT NOT NULL DEFAULT 0
);

create table node_list
(
    id            bigserial primary key,
    name          varchar(255) NOT NULL,
    image         varchar(255)
);

create table node_equipment
(
    id            bigserial primary key,
    equipment_id  bigint  NOT NULL REFERENCES equipment_list,
    node_id       bigint       NOT NULL REFERENCES node_list ON DELETE CASCADE,
    sort_order INT DEFAULT 0
);

create table node_parts
(
    id            bigserial primary key,
    node_id       bigint       NOT NULL REFERENCES node_list ON DELETE CASCADE,
    part_id       bigint       NOT NULL REFERENCES part_list,
    scheme_number    int       NOT NULL
);

create table order_list
(
    id          bigserial primary key,
    user_id     bigint       NOT NULL REFERENCES user_list,
    date_order  timestamp    NOT NULL,
    status      varchar(32)  NOT NULL,
    processing VARCHAR(255),
    tracking_number VARCHAR(255),
    shipping_company VARCHAR(255),
    shipping_date DATE
);

create table order_part_list
(
    id            bigserial primary key,
    order_id      bigint NOT NULL REFERENCES order_list,
    part_list_id  bigint NOT NULL REFERENCES part_list,
    quantity      int    NOT NULL
);

CREATE TABLE IF NOT EXISTS warranty_report (
    id BIGSERIAL PRIMARY KEY,
    report_number VARCHAR(64) NOT NULL,          -- например: "АКТ-2026/11-001"
    user_id BIGINT NOT NULL REFERENCES user_list(id),
    date_from DATE NOT NULL,                     -- Начало периода
    date_to DATE NOT NULL,                       -- Конец периода
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    claimed_amount NUMERIC(12, 2) NOT NULL,      -- Итоговая запрошенная сумма клиентом
    approved_amount NUMERIC(12, 2),              -- Итоговая согласованная сумма из 1С (null пока на проверке)
    status VARCHAR(32) NOT NULL DEFAULT 'NEW',-- 'CREATED', 'APPROVED', 'PAID', 'REJECTED'
    comment_1c VARCHAR(500),                     -- Общий комментарий оператора из 1С
    external_1c_id VARCHAR(64)                   -- Идентификатор документа в 1С (GUID для синхронизации)
);

create table order_warranty
(
    id                  bigserial primary key,
    equipment_id        bigint       NOT NULL REFERENCES equipment_list,
    serial_number       varchar(255) NOT NULL,
    date_sale           date    NOT NULL,
    operating_hours     int,
    oil_level           varchar(32)  NOT NULL,
    oil_condition       varchar(32)  NOT NULL,
    reason              varchar(255) NOT NULL,
    description_defect  varchar(255) NOT NULL,
    files               varchar(255),
    order_id            bigint       NOT NULL REFERENCES order_list,
    repair_cost NUMERIC(12, 2),
    rejection_act_file VARCHAR(255),
    warranty_report_id BIGINT REFERENCES warranty_report(id)
);

create table cart
(
    id                  bigserial primary key,
    user_id             bigint       NOT NULL REFERENCES user_list,
    part_id             bigint       NOT NULL REFERENCES part_list,
    quantity            int
);