package com.project.fcm.identity_service.seed;

import com.project.fcm.identity_service.dtos.requests.CreateUserRequest;
import com.project.fcm.identity_service.models.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class UserData {

    private static final List<String> MAJORS =
            List.of(
                    "Software Engineering",
                    "Information Assurance",
                    "Artificial Intelligence",
                    "Information Systems",
                    "Digital Marketing",
                    "Business Administration",
                    "Graphic Design",
                    "Multimedia Communications"
            );

    private static String randomMajor() {
        return MAJORS.get(ThreadLocalRandom.current().nextInt(MAJORS.size()));
    }

    public static List<SampleUser> sampleUsers() {
        return List.of(
                new SampleUser(
                        "Tran Minh Nhut",
                        "nhuttmce171607@fpt.edu.vn",
                        "CE171607",
                        "Software Engineering",
                        Gender.MALE,
                        LocalDate.of(2002, 12, 2),
                        "student",
                        null
                ),
                new SampleUser(
                        "Tran Minh Nhut",
                        "minhnhut23.work@gmail.com",
                        "ADMIN001",
                        "Admin",
                        Gender.MALE,
                        LocalDate.of(2000, 1, 1),
                        "admin",
                        null
                ),
                new SampleUser(
                        "Duong Anh Tuyet",
                        "clone.vyvy.1@gmail.com",
                        "CE0001",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2001, 1, 1),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894547/avatar-facebook-dep-nu_uckdlc.jpg"
                ),
                new SampleUser(
                        "Tong Minh Nguyet",
                        "clone.vyvy.2@gmail.com",
                        "CE0002",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2002, 2, 2),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894872/co-be-doi-mu-tho-dang-yeu-301e026a_icdgkd.webp"
                ),
                new SampleUser(
                        "Le Ngoc Han",
                        "clone.vyvy.3@gmail.com",
                        "CE0003",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2003, 3, 3),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894582/anh-buon-cho-nu-lam-li-bi-dat_hcvgnb.jpg"
                ),
                new SampleUser(
                        "Truong Tuyet Mai",
                        "clone.vyvy.4@gmail.com",
                        "CE0004",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 4, 4),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894892/co-gai-cuoi-tuoi-dang-yeu-32fd175a_j7dhmq.webp"
                ),
                new SampleUser(
                        "Doan Yen Nhi",
                        "clone.vyvy.5@gmail.com",
                        "CE0005",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2005, 5, 5),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768896559/7677a27de4662203e99094b83c0278d5_q9bjld.jpg"
                ),
                new SampleUser(
                        "Nguyen Thuy Hang",
                        "clone.vyvy.6@gmail.com",
                        "CE0006",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2005, 6, 5),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768897341/249ff9b0e3424140b2c5c013fec3f783_o1m6xz.jpg"
                ),
                new SampleUser(
                        "Vo Tuong Vy",
                        "clone.vyvy.7@gmail.com",
                        "CE0007",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 7, 4),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894749/avatar-facebook-mac-dinh-2_y6ebvo.jpg"
                ),
                new SampleUser(
                        "Tran Thanh Thanh",
                        "clone.vyvy.8@gmail.com",
                        "CE0008",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 8, 8),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768895003/5db822805c4cff25f1c22d5cdae37792_shuj3d.jpg"
                ),
                new SampleUser(
                        "Pham Ngoc Thao Linh",
                        "clone.vyvy.9@gmail.com",
                        "CE0009",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 5, 9),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768895347/thumb-1920-89303_okcdzh.png"
                ),
                new SampleUser(
                        "Ta Khanh Thi",
                        "clone.vyvy.10@gmail.com",
                        "CE0010",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2006, 6, 10),
                        "student",
                        null
                ),
                new SampleUser(
                        "Ho Khanh Bang",
                        "clone.vyvy.11@gmail.com",
                        "CE0011",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2006, 1, 11),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768897406/fa0f3e61ccbe593090a040a3497d3a9a_h82bo6.jpg"
                ),
                new SampleUser(
                        "Do Thuy Lieu",
                        "clone.vyvy.12@gmail.com",
                        "CE0012",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2006, 12, 2),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894636/a0e36dac3b706ddf17815449b4bc33ed_gmftid.jpg"
                ),
                new SampleUser(
                        "Tran Thanh Dat",
                        "clone.vyvy.101@gmail.com",
                        "CE0101",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2001, 1, 2),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768895242/a4df8b3751150174b4bccd394b4a5217_isdh4s.jpg"
                ),
                new SampleUser(
                        "Dang Gia Bao",
                        "clone.vyvy.102@gmail.com",
                        "CE0102",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2002, 2, 3),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768897120/3ec365d652ab654d9c36729dec9cdc92_i4fcjb.jpg"
                ),
                new SampleUser(
                        "Hoang Gia Minh",
                        "clone.vyvy.103@gmail.com",
                        "CE0103",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2003, 3, 4),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768896973/30f1c75f78631370920a1e4558fd7eb1_asfsce.jpg"
                ),
                new SampleUser(
                        "Nguyen Hoang Long",
                        "clone.vyvy.104@gmail.com",
                        "CE0104",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2004, 4, 5),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768895014/3f97eb4a0fa5be34f6dc5a42e78db9b2_a5mykk.jpg"
                ),
                new SampleUser(
                        "Le Phuc An",
                        "clone.vyvy.105@gmail.com",
                        "CE0105",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2005, 5, 6),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768895626/8d6bacbc1a36c03d24601b45b614f3ad_p1sq12.jpg"
                ),
                new SampleUser(
                        "Huynh Quoc Huy",
                        "clone.vyvy.106@gmail.com",
                        "CE0106",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2005, 5, 6),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894521/avatar-facebook-dep-anime_uxgkfj.jpg"
                ),
                new SampleUser(
                        "Trieu Minh Quang",
                        "clone.vyvy.107@gmail.com",
                        "CE0107",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2005, 7, 5),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768895893/5dba32b6824bfa976ada324e334efa47_eylbda.jpg"
                ),
                new SampleUser(
                        "Diep Huy Khanh",
                        "clone.vyvy.108@gmail.com",
                        "CE0108",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2004, 8, 9),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894768/avatar-facebook-cute-4_nr791z.jpg"
                ),
                new SampleUser(
                        "Duong Hung Anh",
                        "clone.vyvy.109@gmail.com",
                        "CE0109",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2004, 5, 10),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768894514/avatar-fb-dep-nu_mggbmz.jpg"
                ),
                new SampleUser(
                        "Tong Dang Khoa",
                        "clone.vyvy.110@gmail.com",
                        "CE0110",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2006, 6, 11),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768897455/d6eaf493010a3c08a2a40c7a63016897_w4xdqf.jpg"
                ),
                new SampleUser(
                        "Vo Thanh Cong",
                        "clone.vyvy.111@gmail.com",
                        "CE0111",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2006, 1, 12),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768896317/992c8755c24051b84073c594e234a426_tjik1c.jpg"
                ),
                new SampleUser(
                        "Pham Bao Nam",
                        "clone.vyvy.112@gmail.com",
                        "CE0112",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2006, 12, 3),
                        "student",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1768896523/c05804e3505d145ba9bec0cc239fa3af_o0wvex.jpg"
                ),
                new SampleUser(
                        "Pham Bao Nam",
                        "nhannqtce150124@fpt.edu.vn",
                        "CE0112",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2006, 12, 3),
                        "admin",
                        null
                )

        );
    }

    @Data
    @AllArgsConstructor
    public static class SampleUser {
        private String name;
        private String email;
        private String code;
        private String major;
        private Gender gender;
        private LocalDate birthday;
        private String role;
        private String avatar;
    }
}
