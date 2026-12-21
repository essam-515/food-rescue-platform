-- Optional fixtures. Disabled accounts have no usable credentials.
INSERT INTO users (full_name,email,password_hash,role,active,latitude,longitude)
VALUES ('Sample kitchen','kitchen@sample.invalid','!','DONOR',false,21.42,39.82),
       ('Sample courier','courier@sample.invalid','!','VOLUNTEER',false,21.43,39.83),
       ('Sample charity','charity@sample.invalid','!','BENEFICIARY',false,21.44,39.84)
ON CONFLICT (email) DO NOTHING;

INSERT INTO donor_profiles(user_id,business_name,latitude,longitude)
SELECT id,'Sample kitchen',latitude,longitude FROM users
WHERE email='kitchen@sample.invalid' AND role='DONOR' AND NOT active
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO volunteer_profiles(user_id,available,latitude,longitude)
SELECT id,false,latitude,longitude FROM users
WHERE email='courier@sample.invalid' AND role='VOLUNTEER' AND NOT active
ON CONFLICT (user_id) DO NOTHING;
