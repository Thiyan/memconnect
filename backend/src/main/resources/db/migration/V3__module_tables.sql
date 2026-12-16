-- MemConnect: schema for all screens in the UI designs.
-- Changes to V1 tables are done here with ALTER (V1 is already on main).
-- Every table except lookup tables has id, created_at, updated_at so entities can extend BaseEntity.
-- Add later changes in a new migration (V4, V5, ...); never edit this file once merged.

-- ============================================================
-- Users: registration form (Create your account)
-- ============================================================
UPDATE app_user SET role = 'SPECIALIST' WHERE role = 'DOCTOR';
UPDATE app_user SET role = 'PATIENT'    WHERE role = 'PERSON_WITH_DEMENTIA';

ALTER TABLE app_user DROP CONSTRAINT app_user_role_check;
ALTER TABLE app_user ADD CONSTRAINT app_user_role_check
    CHECK (role IN ('CAREGIVER', 'VOLUNTEER', 'SPECIALIST', 'PATIENT', 'ADMIN'));

ALTER TABLE app_user
    ADD COLUMN phone               VARCHAR(30),      -- required in the form
    ADD COLUMN terms_accepted_at   TIMESTAMPTZ,      -- "I agree to the Terms and Conditions"
    ADD COLUMN privacy_accepted_at TIMESTAMPTZ;      -- "I have read the Privacy Policy ..."
-- display_name = "Full name"

CREATE TABLE user_profile (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT       NOT NULL UNIQUE REFERENCES app_user (id) ON DELETE CASCADE,
    address             VARCHAR(300),                 -- optional
    postal_code         VARCHAR(20),                  -- required in the form
    city                VARCHAR(100),
    preferred_language  VARCHAR(10)  NOT NULL DEFAULT 'en',
    bio                 VARCHAR(1000),
    avatar_url          VARCHAR(500),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- "Volunteering Preferences (optional)" section of the registration form
CREATE TABLE volunteer_preference (
    id                 BIGSERIAL PRIMARY KEY,
    user_id            BIGINT      NOT NULL UNIQUE REFERENCES app_user (id) ON DELETE CASCADE,
    availability_type  VARCHAR(20)
        CHECK (availability_type IN ('WEEKDAYS', 'WEEKENDS', 'EVENINGS', 'FLEXIBLE')),
    weekly_hours       VARCHAR(30),                   -- e.g. "3-5 hours"
    preferred_days     VARCHAR(500),                  -- free text
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================
-- Forgot password / Reset your password
-- ============================================================
CREATE TABLE password_reset_token (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    token_hash  VARCHAR(255) NOT NULL UNIQUE,         -- store a hash, never the raw token
    expires_at  TIMESTAMPTZ  NOT NULL,
    used_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ============================================================
-- Categories: one table for Knowledge Base, Resource Directory,
-- Community Forum and Fundraising Hub (icon + colour shown in the UI)
-- ============================================================
ALTER TABLE category DROP CONSTRAINT category_name_key;
ALTER TABLE category
    ADD COLUMN type        VARCHAR(20) NOT NULL DEFAULT 'KNOWLEDGE'
        CHECK (type IN ('KNOWLEDGE', 'RESOURCE', 'FORUM', 'FUNDRAISING')),
    ADD COLUMN slug        VARCHAR(100),
    ADD COLUMN description VARCHAR(300),
    ADD COLUMN icon        VARCHAR(50),
    ADD COLUMN color       VARCHAR(20),
    ADD COLUMN sort_order  INT NOT NULL DEFAULT 0;
ALTER TABLE category ALTER COLUMN type DROP DEFAULT;
ALTER TABLE category ADD CONSTRAINT category_type_name_key UNIQUE (type, name);

INSERT INTO category (type, name, slug, icon, color, sort_order) VALUES
    ('RESOURCE', 'Healthcare',              'healthcare',   'plus',           'teal',   1),
    ('RESOURCE', 'Counselling',             'counselling',  'heart',          'purple', 2),
    ('RESOURCE', 'Community',               'community',    'users',          'blue',   3),
    ('RESOURCE', 'Emergency',               'emergency',    'alert-triangle', 'red',    4),
    ('RESOURCE', 'Essentials',              'essentials',   'home',           'amber',  5),
    ('RESOURCE', 'Guidance',                'guidance',     'shield',         'slate',  6),
    ('FORUM',    'Caregiving & Daily Care', 'caregiving',   NULL,             'teal',   1),
    ('FORUM',    'Memory & Wellbeing',      'memory',       NULL,             'purple', 2),
    ('FORUM',    'Activities & Engagement', 'activities',   NULL,             'blue',   3),
    ('FORUM',    'Support & Resources',     'support',      NULL,             'amber',  4),
    ('FORUM',    'General Discussion',      'general',      NULL,             'red',    5),
    ('FUNDRAISING', 'Community',            'community',    NULL,             NULL,     1),
    ('FUNDRAISING', 'Wellbeing',            'wellbeing',    NULL,             NULL,     2);

-- ============================================================
-- Knowledge Base: list shows icon, title, short description (article.summary)
-- ============================================================
ALTER TABLE article ADD COLUMN icon VARCHAR(50);

-- ============================================================
-- Resource Directory: category chips instead of a free-text type
-- ============================================================
ALTER TABLE resource DROP COLUMN type;
ALTER TABLE resource
    ADD COLUMN category_id  BIGINT REFERENCES category (id),
    ADD COLUMN description  VARCHAR(1000),
    ADD COLUMN email        VARCHAR(255),
    ADD COLUMN postal_code  VARCHAR(20);
CREATE INDEX idx_resource_category ON resource (category_id);

-- ============================================================
-- Emergency Contacts page (and the "Emergency" button)
-- ============================================================
CREATE TABLE emergency_contact (
    id           BIGSERIAL PRIMARY KEY,
    country      VARCHAR(2)   NOT NULL DEFAULT 'AT',
    number       VARCHAR(30)  NOT NULL,
    title        VARCHAR(100) NOT NULL,
    description  VARCHAR(300),
    severity     VARCHAR(20)  NOT NULL DEFAULT 'URGENT'
        CHECK (severity IN ('URGENT', 'SUPPORT')),       -- red vs dark button
    sort_order   INT          NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

INSERT INTO emergency_contact (number, title, description, severity, sort_order) VALUES
    ('144', 'Medical emergency / ambulance', 'Urgent medical assistance and ambulance.',       'URGENT',  1),
    ('133', 'Police',                        'Immediate danger or a missing person.',          'URGENT',  2),
    ('142', 'Crisis & emotional support',    'Confidential support, including for caregivers.', 'SUPPORT', 3);

-- ============================================================
-- Community Forum: discussions and replies
-- ============================================================
CREATE TABLE post (
    id              BIGSERIAL PRIMARY KEY,
    author_id       BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    category_id     BIGINT       REFERENCES category (id),
    title           VARCHAR(200) NOT NULL,             -- "Topic / Headline"
    body            TEXT         NOT NULL,             -- "Topic Details"
    attachment_url  VARCHAR(500),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_post_category ON post (category_id);
CREATE INDEX idx_post_created ON post (created_at DESC);

CREATE TABLE comment (                                 -- "Write a reply..."
    id          BIGSERIAL PRIMARY KEY,
    post_id     BIGINT      NOT NULL REFERENCES post (id) ON DELETE CASCADE,
    author_id   BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    body        TEXT        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_comment_post ON comment (post_id);

-- ============================================================
-- Create Event + "Accept Events" on the volunteer dashboard
-- ============================================================
CREATE TABLE event (
    id                 BIGSERIAL PRIMARY KEY,
    created_by         BIGINT       NOT NULL REFERENCES app_user (id),
    title              VARCHAR(200) NOT NULL,
    details            TEXT         NOT NULL,
    starts_at          TIMESTAMPTZ  NOT NULL,          -- Date + Time fields
    location           VARCHAR(300) NOT NULL,
    contact_info       VARCHAR(255) NOT NULL,          -- email or phone
    attachment_url     VARCHAR(500),
    volunteers_needed  INT          NOT NULL DEFAULT 0 CHECK (volunteers_needed >= 0),
    status             VARCHAR(20)  NOT NULL DEFAULT 'UPCOMING'
        CHECK (status IN ('UPCOMING', 'COMPLETED', 'CANCELLED')),
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_event_starts ON event (starts_at);

CREATE TABLE event_volunteer (
    id            BIGSERIAL PRIMARY KEY,
    event_id      BIGINT      NOT NULL REFERENCES event (id) ON DELETE CASCADE,
    volunteer_id  BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    status        VARCHAR(20) NOT NULL DEFAULT 'ACCEPTED'
        CHECK (status IN ('ACCEPTED', 'CANCELLED', 'ATTENDED')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT event_volunteer_unique UNIQUE (event_id, volunteer_id)
);

-- ============================================================
-- Volunteer dashboard: "Shared Support Requests" and "Local Volunteer Tasks"
-- A request becomes a task once a volunteer takes it.
-- ============================================================
CREATE TABLE support_request (
    id            BIGSERIAL PRIMARY KEY,
    requester_id  BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    volunteer_id  BIGINT       REFERENCES app_user (id) ON DELETE SET NULL,
    title         VARCHAR(200) NOT NULL,               -- "Grocery shopping support"
    description   VARCHAR(1000),                       -- "Help with weekly groceries"
    needed_at     TIMESTAMPTZ,                         -- "Today", "Tomorrow"
    location      VARCHAR(300),
    status        VARCHAR(20)  NOT NULL DEFAULT 'OPEN'
        CHECK (status IN ('OPEN', 'ASSIGNED', 'COMPLETED', 'CANCELLED')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_support_request_status ON support_request (status);
CREATE INDEX idx_support_request_volunteer ON support_request (volunteer_id);

-- "Verified hours": hours are logged per event or task and verified by an admin/requester.
-- Each row points to exactly one source: an event OR a support request.
CREATE TABLE volunteer_hours (
    id                  BIGSERIAL PRIMARY KEY,
    volunteer_id        BIGINT        NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    event_id            BIGINT        REFERENCES event (id) ON DELETE CASCADE,
    support_request_id  BIGINT        REFERENCES support_request (id) ON DELETE CASCADE,
    hours               NUMERIC(5, 2) NOT NULL CHECK (hours > 0),
    status        VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'VERIFIED', 'REJECTED')),
    verified_by   BIGINT        REFERENCES app_user (id),
    verified_at   TIMESTAMPTZ,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT volunteer_hours_one_source CHECK (
        (event_id IS NOT NULL AND support_request_id IS NULL) OR
        (event_id IS NULL AND support_request_id IS NOT NULL))
);
CREATE INDEX idx_volunteer_hours_volunteer ON volunteer_hours (volunteer_id);
CREATE INDEX idx_volunteer_hours_event ON volunteer_hours (event_id);
CREATE INDEX idx_volunteer_hours_request ON volunteer_hours (support_request_id);

-- ============================================================
-- Rewards & Badges (volunteer dashboard)
-- ============================================================
CREATE TABLE badge (
    id             BIGSERIAL PRIMARY KEY,
    code           VARCHAR(50)  NOT NULL UNIQUE,
    name           VARCHAR(100) NOT NULL,
    description    VARCHAR(300),
    icon           VARCHAR(50),
    criteria_type  VARCHAR(30)  NOT NULL
        CHECK (criteria_type IN ('VERIFIED_HOURS', 'TASKS_COMPLETED', 'MEMBUDDY_REPLIES', 'EVENTS_ATTENDED',
                                 'TOTAL_POINTS', 'POSTS', 'CONNECTIONS')),
    threshold      INT          NOT NULL CHECK (threshold > 0),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE user_badge (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    badge_id    BIGINT      NOT NULL REFERENCES badge (id) ON DELETE CASCADE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),    -- = awarded at
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT user_badge_unique UNIQUE (user_id, badge_id)
);

-- The "next milestone" bar (e.g. 80 / 250 hours) = next VERIFIED_HOURS badge not yet earned
INSERT INTO badge (code, name, description, icon, criteria_type, threshold) VALUES
    ('HELPING_HAND',    'Helping Hand',    'Completed your first volunteer task',  'heart',  'TASKS_COMPLETED',  1),
    ('GOOD_LISTENER',   'Good Listener',   'Replied to 5 MemBuddy messages',       'star',   'MEMBUDDY_REPLIES', 5),
    ('HOURS_10',        '10+ Hours',       'Volunteered 10 verified hours',        'sparkle','VERIFIED_HOURS',   10),
    ('HOURS_50',        '50+ Hours',       'Volunteered 50 verified hours',        'award',  'VERIFIED_HOURS',   50),
    ('HOURS_250',       '250+ Hours',      'Volunteered 250 verified hours',       'trophy', 'VERIFIED_HOURS',   250),
    ('EVENT_REGULAR',   'Event Regular',   'Volunteered at 5 events',              'calendar','EVENTS_ATTENDED', 5);

-- ============================================================
-- MemBuddy: live chat support (user messages, volunteer replies)
-- ============================================================
CREATE TABLE membuddy_message (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    content     TEXT        NOT NULL,                  -- typed or a quick message
    status      VARCHAR(20) NOT NULL DEFAULT 'OPEN'
        CHECK (status IN ('OPEN', 'DONE')),            -- "Mark done"
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_membuddy_message_status ON membuddy_message (status);

CREATE TABLE membuddy_reply (                          -- volunteers answer "MemBuddy Requests"
    id            BIGSERIAL PRIMARY KEY,
    message_id    BIGINT      NOT NULL REFERENCES membuddy_message (id) ON DELETE CASCADE,
    responder_id  BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    content       TEXT        NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_membuddy_reply_message ON membuddy_reply (message_id);

-- ============================================================
-- Fundraising Hub: Request a Fund + Fundraising Approvals
-- ============================================================
CREATE TABLE fundraising_campaign (
    id              BIGSERIAL PRIMARY KEY,
    created_by      BIGINT        REFERENCES app_user (id) ON DELETE SET NULL,
    category_id     BIGINT        REFERENCES category (id),
    title           VARCHAR(200)  NOT NULL,
    requester_name  VARCHAR(100)  NOT NULL,
    email           VARCHAR(255)  NOT NULL,
    description     TEXT          NOT NULL,
    goal_amount     NUMERIC(10, 2) NOT NULL CHECK (goal_amount > 0),
    raised_amount   NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (raised_amount >= 0),
    link_url        VARCHAR(500),                       -- image or external campaign link
    status          VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    reviewed_by     BIGINT        REFERENCES app_user (id),
    reviewed_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_campaign_status ON fundraising_campaign (status);

-- ============================================================
-- Notifications ("MemBuddy Notification" in the volunteer menu)
-- ============================================================
CREATE TABLE notification (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    type        VARCHAR(30)  NOT NULL
        CHECK (type IN ('MEMBUDDY_MESSAGE', 'MEMBUDDY_REPLY', 'SUPPORT_REQUEST', 'EVENT', 'CAMPAIGN_REVIEWED',
                        'BADGE_EARNED', 'CONNECTION_REQUEST', 'GOAL_COMPLETED')),
    title       VARCHAR(200) NOT NULL,
    link        VARCHAR(300),
    read_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_notification_user_unread ON notification (user_id) WHERE read_at IS NULL;

-- ############################################################
-- Features kept without a screen yet: relationship map, points, goals, AI chatbot
-- ############################################################

-- ============================================================
-- Relationship map: requester asks receiver to connect; receiver accepts or declines
-- ============================================================
CREATE TABLE connection (
    id            BIGSERIAL PRIMARY KEY,
    requester_id  BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    receiver_id   BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    type          VARCHAR(30) NOT NULL
        CHECK (type IN ('FAMILY', 'CAREGIVER', 'VOLUNTEER', 'SPECIALIST', 'FRIEND')),
    status        VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT connection_not_self CHECK (requester_id <> receiver_id),
    CONSTRAINT connection_unique_pair UNIQUE (requester_id, receiver_id)
);
CREATE INDEX idx_connection_receiver ON connection (receiver_id);

-- ============================================================
-- Points: one row per action that earns points; a user's total = SUM(points)
-- ============================================================
CREATE TABLE points_entry (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    points        INT         NOT NULL,
    reason        VARCHAR(30) NOT NULL
        CHECK (reason IN ('POST_CREATED', 'COMMENT_CREATED', 'VOLUNTEER_HOURS', 'TASK_COMPLETED',
                          'EVENT_ATTENDED', 'MEMBUDDY_REPLY', 'CONNECTION_MADE', 'GOAL_COMPLETED')),
    reference_id  BIGINT,       -- id of the post, task, event, ... that earned the points
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_points_user ON points_entry (user_id);

-- ============================================================
-- Goals: personal targets, e.g. "Volunteer 20 hours by March"
-- ============================================================
CREATE TABLE goal (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    title         VARCHAR(200) NOT NULL,
    target_type   VARCHAR(30)  NOT NULL
        CHECK (target_type IN ('VERIFIED_HOURS', 'TASKS_COMPLETED', 'EVENTS_ATTENDED', 'POSTS', 'CONNECTIONS', 'POINTS')),
    target_value  INT          NOT NULL CHECK (target_value > 0),
    deadline      DATE,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'EXPIRED')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_goal_user ON goal (user_id);

-- ============================================================
-- AI chatbot (RAG): table used by Spring AI's PgVectorStore
-- (OpenAI text-embedding-3-small = 1536 dimensions).
-- Set spring.ai.vectorstore.pgvector.initialize-schema=false; Flyway owns this table.
-- metadata holds e.g. {"articleId": 3, "title": "..."} for sources in answers.
-- (V1's article_chunk is not used by Spring AI.)
-- ============================================================
CREATE TABLE vector_store (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    content    TEXT,
    metadata   JSON,
    embedding  vector(1536)
);
CREATE INDEX idx_vector_store_embedding ON vector_store USING hnsw (embedding vector_cosine_ops);
