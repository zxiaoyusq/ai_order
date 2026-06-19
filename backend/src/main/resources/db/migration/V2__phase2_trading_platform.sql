-- ============================================================
-- V2 Phase 2 trading platform
-- ============================================================

ALTER TABLE project_order DROP CONSTRAINT IF EXISTS project_order_status_check;
ALTER TABLE project_order
  ADD CONSTRAINT project_order_status_check
  CHECK (status IN (
    'WAIT_PAY',
    'PAID_ESCROW',
    'IN_PROGRESS',
    'WAIT_ACCEPTANCE',
    'COMPLETED',
    'REFUNDING',
    'REFUNDED',
    'DISPUTING',
    'CANCELLED'
  ));

ALTER TABLE message DROP CONSTRAINT IF EXISTS message_message_type_check;
ALTER TABLE message
  ADD CONSTRAINT message_message_type_check
  CHECK (message_type IN (
    'TEXT',
    'DEMAND_CARD',
    'SERVICE_CARD',
    'QUOTE_CARD',
    'ORDER_CARD',
    'MILESTONE_CARD',
    'SYSTEM'
  ));

CREATE TABLE audit_log (
  id BIGSERIAL PRIMARY KEY,
  actor_user_id BIGINT NULL REFERENCES app_user(id),
  actor_role VARCHAR(32),
  action VARCHAR(64) NOT NULL,
  target_type VARCHAR(64) NOT NULL,
  target_id BIGINT,
  before_data JSONB,
  after_data JSONB,
  ip_address VARCHAR(64),
  user_agent VARCHAR(512),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_log_actor ON audit_log(actor_user_id);
CREATE INDEX idx_audit_log_target ON audit_log(target_type, target_id);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at DESC);

CREATE TABLE event_tracking (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NULL REFERENCES app_user(id),
  event_type VARCHAR(64) NOT NULL,
  target_type VARCHAR(64),
  target_id BIGINT,
  properties JSONB,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_event_tracking_user ON event_tracking(user_id);
CREATE INDEX idx_event_tracking_event ON event_tracking(event_type);
CREATE INDEX idx_event_tracking_created_at ON event_tracking(created_at DESC);

CREATE TABLE payment_order (
  id BIGSERIAL PRIMARY KEY,
  payment_no VARCHAR(64) NOT NULL UNIQUE,
  order_id BIGINT NOT NULL REFERENCES project_order(id),
  client_user_id BIGINT NOT NULL REFERENCES app_user(id),
  amount NUMERIC(10,2) NOT NULL,
  channel VARCHAR(32) NOT NULL DEFAULT 'MOCK',
  status VARCHAR(32) NOT NULL DEFAULT 'CREATED'
    CHECK (status IN ('CREATED', 'PAYING', 'PAID', 'FAILED', 'CLOSED', 'REFUNDED')),
  idempotency_key VARCHAR(128),
  paid_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uk_payment_order_idempotency ON payment_order(idempotency_key) WHERE idempotency_key IS NOT NULL;
CREATE INDEX idx_payment_order_order ON payment_order(order_id);
CREATE INDEX idx_payment_order_client ON payment_order(client_user_id);
CREATE INDEX idx_payment_order_status ON payment_order(status);

CREATE TABLE payment_transaction (
  id BIGSERIAL PRIMARY KEY,
  payment_order_id BIGINT NOT NULL REFERENCES payment_order(id),
  order_id BIGINT NOT NULL REFERENCES project_order(id),
  transaction_no VARCHAR(64) NOT NULL UNIQUE,
  channel VARCHAR(32) NOT NULL DEFAULT 'MOCK',
  amount NUMERIC(10,2) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'SUCCESS'
    CHECK (status IN ('SUCCESS', 'FAILED', 'REFUND_SUCCESS', 'REFUND_FAILED')),
  raw_payload JSONB,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payment_transaction_order ON payment_transaction(order_id);
CREATE INDEX idx_payment_transaction_payment_order ON payment_transaction(payment_order_id);
CREATE INDEX idx_payment_transaction_created_at ON payment_transaction(created_at DESC);

CREATE TABLE wallet_account (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE REFERENCES app_user(id),
  balance NUMERIC(12,2) NOT NULL DEFAULT 0,
  frozen_balance NUMERIC(12,2) NOT NULL DEFAULT 0,
  pending_settlement NUMERIC(12,2) NOT NULL DEFAULT 0,
  total_income NUMERIC(12,2) NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE platform_commission (
  id BIGSERIAL PRIMARY KEY,
  order_id BIGINT NOT NULL REFERENCES project_order(id),
  payment_order_id BIGINT REFERENCES payment_order(id),
  developer_user_id BIGINT NOT NULL REFERENCES app_user(id),
  order_amount NUMERIC(10,2) NOT NULL,
  commission_rate NUMERIC(5,4) NOT NULL DEFAULT 0.1000,
  commission_amount NUMERIC(10,2) NOT NULL,
  developer_settlement_amount NUMERIC(10,2) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (status IN ('PENDING', 'SETTLED', 'CANCELLED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  settled_at TIMESTAMPTZ
);

CREATE INDEX idx_platform_commission_order ON platform_commission(order_id);
CREATE INDEX idx_platform_commission_developer ON platform_commission(developer_user_id);
CREATE INDEX idx_platform_commission_status ON platform_commission(status);

CREATE TABLE withdraw_request (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES app_user(id),
  amount NUMERIC(10,2) NOT NULL,
  account_info TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'PAID', 'CANCELLED')),
  audit_note TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_withdraw_request_user ON withdraw_request(user_id);
CREATE INDEX idx_withdraw_request_status ON withdraw_request(status);

CREATE TABLE project_milestone (
  id BIGSERIAL PRIMARY KEY,
  order_id BIGINT NOT NULL REFERENCES project_order(id) ON DELETE CASCADE,
  title VARCHAR(128) NOT NULL,
  description TEXT,
  amount NUMERIC(10,2) NOT NULL,
  sort_order INT NOT NULL DEFAULT 1,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (status IN ('PENDING', 'IN_PROGRESS', 'WAIT_ACCEPTANCE', 'ACCEPTED', 'REJECTED', 'CANCELLED')),
  delivery_note TEXT,
  submitted_at TIMESTAMPTZ,
  accepted_at TIMESTAMPTZ,
  rejected_at TIMESTAMPTZ,
  reject_reason TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_project_milestone_order ON project_milestone(order_id, sort_order);
CREATE INDEX idx_project_milestone_status ON project_milestone(status);

CREATE TABLE review (
  id BIGSERIAL PRIMARY KEY,
  order_id BIGINT NOT NULL REFERENCES project_order(id),
  reviewer_user_id BIGINT NOT NULL REFERENCES app_user(id),
  reviewee_user_id BIGINT NOT NULL REFERENCES app_user(id),
  reviewer_role VARCHAR(32) NOT NULL CHECK (reviewer_role IN ('CLIENT', 'DEVELOPER')),
  rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
  content TEXT,
  visible BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE(order_id, reviewer_user_id)
);

CREATE INDEX idx_review_order ON review(order_id);
CREATE INDEX idx_review_reviewee ON review(reviewee_user_id, visible);
CREATE INDEX idx_review_created_at ON review(created_at DESC);

CREATE TABLE developer_stats (
  developer_user_id BIGINT PRIMARY KEY REFERENCES app_user(id),
  rating NUMERIC(3,2) NOT NULL DEFAULT 0,
  review_count INT NOT NULL DEFAULT 0,
  deal_count INT NOT NULL DEFAULT 0,
  completed_order_count INT NOT NULL DEFAULT 0,
  cancelled_order_count INT NOT NULL DEFAULT 0,
  completion_rate NUMERIC(5,4) NOT NULL DEFAULT 0,
  positive_rate NUMERIC(5,4) NOT NULL DEFAULT 0,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE client_stats (
  client_user_id BIGINT PRIMARY KEY REFERENCES app_user(id),
  demand_count INT NOT NULL DEFAULT 0,
  completed_order_count INT NOT NULL DEFAULT 0,
  cancelled_order_count INT NOT NULL DEFAULT 0,
  cancel_rate NUMERIC(5,4) NOT NULL DEFAULT 0,
  review_count INT NOT NULL DEFAULT 0,
  rating NUMERIC(3,2) NOT NULL DEFAULT 0,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE demand ADD COLUMN IF NOT EXISTS embedding JSONB;
ALTER TABLE service_package ADD COLUMN IF NOT EXISTS embedding JSONB;
ALTER TABLE developer_profile ADD COLUMN IF NOT EXISTS embedding JSONB;

CREATE INDEX IF NOT EXISTS idx_demand_search ON demand
  USING GIN (to_tsvector('simple',
    coalesce(title, '') || ' ' || coalesce(category, '') || ' ' || coalesce(description, '') || ' ' || coalesce(skills, '')
  ));

CREATE INDEX IF NOT EXISTS idx_service_package_search ON service_package
  USING GIN (to_tsvector('simple',
    coalesce(title, '') || ' ' || coalesce(category, '') || ' ' || coalesce(description, '') || ' ' || coalesce(deliverables, '')
  ));

CREATE INDEX IF NOT EXISTS idx_developer_profile_search ON developer_profile
  USING GIN (to_tsvector('simple',
    coalesce(title, '') || ' ' || coalesce(bio, '') || ' ' || coalesce(skills, '') || ' ' || coalesce(service_categories, '')
  ));

INSERT INTO wallet_account (user_id)
SELECT id FROM app_user
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO developer_stats (developer_user_id, rating, review_count, deal_count, completed_order_count, completion_rate, positive_rate)
SELECT u.id, COALESCE(dp.rating, 0), 0, 0, 0, 0, 0
FROM app_user u
LEFT JOIN developer_profile dp ON dp.user_id = u.id
WHERE u.role = 'DEVELOPER'
ON CONFLICT (developer_user_id) DO NOTHING;

INSERT INTO client_stats (client_user_id, demand_count)
SELECT u.id, (
  SELECT COUNT(*)::INT FROM demand d WHERE d.client_user_id = u.id
)
FROM app_user u
WHERE u.role = 'CLIENT'
ON CONFLICT (client_user_id) DO NOTHING;

