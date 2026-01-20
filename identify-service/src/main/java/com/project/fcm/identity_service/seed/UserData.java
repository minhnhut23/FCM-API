package com.project.fcm.identity_service.seed;

import com.project.fcm.identity_service.dtos.requests.CreateUserRequest;
import com.project.fcm.identity_service.models.enums.Gender;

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

    public static List<CreateUserRequest> sampleUsers() {
        return List.of(
                new CreateUserRequest(
                        "Tran Minh Nhut",
                        "nhuttmce171607@fpt.edu.vn",
                        "CE171607",
                        "Software Engineering",
                        Gender.MALE,
                        LocalDate.of(2002, 12, 2),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Tran Minh Nhut",
                        "minhnhut23.work@gmail.com",
                        "ADMIN001",
                        "Admin",
                        Gender.MALE,
                        LocalDate.of(2000, 1, 1),
                        "admin",
                        null
                ),
                new CreateUserRequest(
                        "Duong Anh Tuyet",
                        "clone.vyvy.1@gmail.com",
                        "CE0001",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2001, 1, 1),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Tong Minh Nguyet",
                        "clone.vyvy.2@gmail.com",
                        "CE0002",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2002, 2, 2),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Le Ngoc Han",
                        "clone.vyvy.3@gmail.com",
                        "CE0003",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2003, 3, 3),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Truong Tuyet Mai",
                        "clone.vyvy.4@gmail.com",
                        "CE0004",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 4, 4),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Doan Yen Nhi",
                        "clone.vyvy.5@gmail.com",
                        "CE0005",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2005, 5, 5),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Nguyen Thuy Hang",
                        "clone.vyvy.6@gmail.com",
                        "CE0006",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2005, 6, 5),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Vo Tuong Vy",
                        "clone.vyvy.7@gmail.com",
                        "CE0007",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 7, 4),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Tran Thanh Thanh",
                        "clone.vyvy.8@gmail.com",
                        "CE0008",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 8, 8),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Pham Ngoc Thao Linh",
                        "clone.vyvy.9@gmail.com",
                        "CE0009",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2004, 5, 9),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Ta Khanh Thi",
                        "clone.vyvy.10@gmail.com",
                        "CE0010",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2006, 6, 10),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Ho Khanh Bang",
                        "clone.vyvy.11@gmail.com",
                        "CE0011",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2006, 1, 11),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Do Thuy Lieu",
                        "clone.vyvy.12@gmail.com",
                        "CE0012",
                        randomMajor(),
                        Gender.FEMALE,
                        LocalDate.of(2006, 12, 2),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Tran Thanh Dat",
                        "clone.vyvy.101@gmail.com",
                        "CE0101",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2001, 1, 2),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Dang Gia Bao",
                        "clone.vyvy.102@gmail.com",
                        "CE0102",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2002, 2, 3),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Hoang Gia Minh",
                        "clone.vyvy.103@gmail.com",
                        "CE0103",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2003, 3, 4),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Nguyen Hoang Long",
                        "clone.vyvy.104@gmail.com",
                        "CE0104",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2004, 4, 5),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Le Phuc An",
                        "clone.vyvy.105@gmail.com",
                        "CE0105",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2005, 5, 6),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Huynh Quoc Huy",
                        "clone.vyvy.106@gmail.com",
                        "CE0106",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2005, 5, 6),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Trieu Minh Quang",
                        "clone.vyvy.107@gmail.com",
                        "CE0107",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2005, 7, 5),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Diep Huy Khanh",
                        "clone.vyvy.108@gmail.com",
                        "CE0108",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2004, 8, 9),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Duong Hung Anh",
                        "clone.vyvy.109@gmail.com",
                        "CE0109",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2004, 5, 10),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Tong Dang Khoa",
                        "clone.vyvy.110@gmail.com",
                        "CE0110",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2006, 6, 11),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Vo Thanh Cong",
                        "clone.vyvy.111@gmail.com",
                        "CE0111",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2006, 1, 12),
                        "student",
                        null
                ),
                new CreateUserRequest(
                        "Pham Bao Nam",
                        "clone.vyvy.112@gmail.com",
                        "CE0112",
                        randomMajor(),
                        Gender.MALE,
                        LocalDate.of(2006, 12, 3),
                        "student",
                        null
                ),
                new CreateUserRequest(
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
}
