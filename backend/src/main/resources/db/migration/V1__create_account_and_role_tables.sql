CREATE TABLE universities (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    code VARCHAR(32) NOT NULL,
    name VARCHAR(200) NOT NULL,
    CONSTRAINT pk_universities PRIMARY KEY (id),
    CONSTRAINT uq_universities_code UNIQUE (code),
    CONSTRAINT ck_universities_code CHECK (btrim(code) <> ''),
    CONSTRAINT ck_universities_name CHECK (btrim(name) <> '')
);

CREATE TABLE majors (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    university_id BIGINT NOT NULL,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(160) NOT NULL,
    CONSTRAINT pk_majors PRIMARY KEY (id),
    CONSTRAINT fk_majors_university_id FOREIGN KEY (university_id)
        REFERENCES universities (id) ON DELETE RESTRICT ON UPDATE NO ACTION,
    CONSTRAINT uq_majors_university_id_code UNIQUE (university_id, code),
    CONSTRAINT ck_majors_code CHECK (btrim(code) <> ''),
    CONSTRAINT ck_majors_name CHECK (btrim(name) <> '')
);

-- Giữ nguyên định danh ngành khi sửa tên hiển thị.
CREATE FUNCTION prevent_major_key_change() RETURNS trigger
LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Không được đổi trường hoặc mã ngành'
        USING ERRCODE = '23514', CONSTRAINT = 'ck_majors_immutable_key';
END;
$$;

CREATE TRIGGER trg_majors_immutable_key
    BEFORE UPDATE ON majors
    FOR EACH ROW
    WHEN (OLD.university_id IS DISTINCT FROM NEW.university_id OR OLD.code IS DISTINCT FROM NEW.code)
    EXECUTE FUNCTION prevent_major_key_change();

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    university_id BIGINT,
    major_id BIGINT,
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT fk_users_university_id FOREIGN KEY (university_id)
        REFERENCES universities (id) ON DELETE RESTRICT ON UPDATE NO ACTION,
    CONSTRAINT fk_users_major_id FOREIGN KEY (major_id)
        REFERENCES majors (id) ON DELETE RESTRICT ON UPDATE NO ACTION,
    CONSTRAINT ck_users_email CHECK (btrim(email) <> ''),
    CONSTRAINT ck_users_email_normalized CHECK (email = lower(btrim(email))),
    CONSTRAINT ck_users_password_hash CHECK (btrim(password_hash) <> ''),
    CONSTRAINT ck_users_display_name CHECK (btrim(display_name) <> ''),
    CONSTRAINT ck_users_status CHECK (status IN ('ACTIVE', 'LOCKED')),
    CONSTRAINT ck_users_major_requires_university CHECK (major_id IS NULL OR university_id IS NOT NULL)
);

CREATE TABLE roles (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    code VARCHAR(16) NOT NULL,
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uq_roles_code UNIQUE (code),
    CONSTRAINT ck_roles_code CHECK (code IN ('USER', 'ADMIN'))
);

INSERT INTO roles (code) VALUES ('USER'), ('ADMIN');

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user_id FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE ON UPDATE NO ACTION,
    CONSTRAINT fk_user_roles_role_id FOREIGN KEY (role_id)
        REFERENCES roles (id) ON DELETE CASCADE ON UPDATE NO ACTION
);
