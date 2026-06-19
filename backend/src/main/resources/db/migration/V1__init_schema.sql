-- ============================================================
-- V1 初始化 schema
-- ============================================================

CREATE TABLE app_user (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  nickname VARCHAR(64),
  avatar_url VARCHAR(512),
  role VARCHAR(32) NOT NULL CHECK (role IN ('CLIENT', 'DEVELOPER', 'ADMIN')),
  email VARCHAR(128),
  phone VARCHAR(32),
  status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'DISABLED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_app_user_role ON app_user(role);
CREATE INDEX idx_app_user_status ON app_user(status);


CREATE TABLE developer_profile (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE REFERENCES app_user(id),
  title VARCHAR(128),
  bio TEXT,
  skills VARCHAR(1024),
  service_categories VARCHAR(1024),
  years_of_experience INT NOT NULL DEFAULT 0,
  price_min NUMERIC(10,2),
  price_max NUMERIC(10,2),
  available_status VARCHAR(32) NOT NULL DEFAULT 'AVAILABLE'
    CHECK (available_status IN ('AVAILABLE', 'BUSY', 'UNAVAILABLE')),
  location VARCHAR(128),
  rating NUMERIC(3,2) NOT NULL DEFAULT 0,
  case_description TEXT,
  audit_status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (audit_status IN ('PENDING', 'APPROVED', 'REJECTED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_developer_profile_audit_status ON developer_profile(audit_status);
CREATE INDEX idx_developer_profile_available_status ON developer_profile(available_status);


CREATE TABLE service_package (
  id BIGSERIAL PRIMARY KEY,
  developer_user_id BIGINT NOT NULL REFERENCES app_user(id),
  title VARCHAR(128) NOT NULL,
  category VARCHAR(64) NOT NULL,
  description TEXT,
  deliverables TEXT,
  exclusions TEXT,
  price NUMERIC(10,2) NOT NULL,
  delivery_days INT NOT NULL,
  after_sales TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'DRAFT'
    CHECK (status IN ('DRAFT', 'ONLINE', 'OFFLINE')),
  audit_status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (audit_status IN ('PENDING', 'APPROVED', 'REJECTED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_service_package_developer ON service_package(developer_user_id);
CREATE INDEX idx_service_package_category ON service_package(category);
CREATE INDEX idx_service_package_status ON service_package(status);
CREATE INDEX idx_service_package_audit_status ON service_package(audit_status);


CREATE TABLE demand (
  id BIGSERIAL PRIMARY KEY,
  client_user_id BIGINT NOT NULL REFERENCES app_user(id),
  title VARCHAR(128) NOT NULL,
  category VARCHAR(64) NOT NULL,
  description TEXT NOT NULL,
  skills VARCHAR(1024),
  budget_min NUMERIC(10,2),
  budget_max NUMERIC(10,2),
  expected_delivery_days INT,
  remote BOOLEAN NOT NULL DEFAULT TRUE,
  status VARCHAR(32) NOT NULL DEFAULT 'DRAFT'
    CHECK (status IN ('DRAFT', 'PUBLISHED', 'COMMUNICATING', 'SELECTED', 'IN_PROGRESS', 'COMPLETED', 'CLOSED')),
  audit_status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (audit_status IN ('PENDING', 'APPROVED', 'REJECTED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_demand_client ON demand(client_user_id);
CREATE INDEX idx_demand_category ON demand(category);
CREATE INDEX idx_demand_status ON demand(status);
CREATE INDEX idx_demand_audit_status ON demand(audit_status);
CREATE INDEX idx_demand_created_at ON demand(created_at DESC);


CREATE TABLE quote (
  id BIGSERIAL PRIMARY KEY,
  demand_id BIGINT NOT NULL REFERENCES demand(id),
  developer_user_id BIGINT NOT NULL REFERENCES app_user(id),
  client_user_id BIGINT NOT NULL REFERENCES app_user(id),
  amount NUMERIC(10,2) NOT NULL,
  delivery_days INT NOT NULL,
  solution TEXT,
  deliverables TEXT,
  milestones TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (status IN ('PENDING', 'VIEWED', 'ACCEPTED', 'REJECTED', 'WITHDRAWN')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_quote_demand ON quote(demand_id);
CREATE INDEX idx_quote_developer ON quote(developer_user_id);
CREATE INDEX idx_quote_client ON quote(client_user_id);
CREATE INDEX idx_quote_status ON quote(status);


CREATE TABLE project_order (
  id BIGSERIAL PRIMARY KEY,
  order_no VARCHAR(64) NOT NULL UNIQUE,
  demand_id BIGINT NOT NULL REFERENCES demand(id),
  quote_id BIGINT NOT NULL REFERENCES quote(id),
  client_user_id BIGINT NOT NULL REFERENCES app_user(id),
  developer_user_id BIGINT NOT NULL REFERENCES app_user(id),
  amount NUMERIC(10,2) NOT NULL,
  delivery_note TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'WAIT_PAY'
    CHECK (status IN ('WAIT_CONFIRM', 'WAIT_PAY', 'PAID', 'IN_PROGRESS', 'WAIT_ACCEPTANCE', 'COMPLETED', 'CANCELLED')),
  paid_at TIMESTAMPTZ NULL,
  completed_at TIMESTAMPTZ NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_project_order_client ON project_order(client_user_id);
CREATE INDEX idx_project_order_developer ON project_order(developer_user_id);
CREATE INDEX idx_project_order_status ON project_order(status);
CREATE INDEX idx_project_order_created_at ON project_order(created_at DESC);


CREATE TABLE conversation (
  id BIGSERIAL PRIMARY KEY,
  client_user_id BIGINT NOT NULL REFERENCES app_user(id),
  developer_user_id BIGINT NOT NULL REFERENCES app_user(id),
  demand_id BIGINT NULL REFERENCES demand(id),
  service_package_id BIGINT NULL REFERENCES service_package(id),
  last_message TEXT,
  last_message_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_conversation_client ON conversation(client_user_id);
CREATE INDEX idx_conversation_developer ON conversation(developer_user_id);
CREATE INDEX idx_conversation_last_message_at ON conversation(last_message_at DESC);


CREATE TABLE message (
  id BIGSERIAL PRIMARY KEY,
  conversation_id BIGINT NOT NULL REFERENCES conversation(id),
  sender_user_id BIGINT NOT NULL REFERENCES app_user(id),
  receiver_user_id BIGINT NOT NULL REFERENCES app_user(id),
  message_type VARCHAR(32) NOT NULL DEFAULT 'TEXT'
    CHECK (message_type IN ('TEXT', 'DEMAND_CARD', 'SERVICE_CARD', 'QUOTE_CARD', 'ORDER_CARD')),
  content TEXT NOT NULL,
  card_ref_id BIGINT NULL,
  read_status BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_message_conversation ON message(conversation_id);
CREATE INDEX idx_message_receiver_read ON message(receiver_user_id, read_status);
CREATE INDEX idx_message_created_at ON message(created_at DESC);
