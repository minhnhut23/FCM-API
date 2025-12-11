package com.project.fcm.post_service.seed;

import com.project.fcm.post_service.dtos.requests.CreateCommentDataRequest;
import com.project.fcm.post_service.dtos.requests.CreateCommentRequest;
import com.project.fcm.post_service.dtos.requests.CreatePostDataRequest;
import com.project.fcm.post_service.dtos.requests.CreatePostInteractionDataRequest;

import java.util.List;

public class PostData {
    public static List<CreatePostDataRequest> samplePost(){
        return List.of(
                new CreatePostDataRequest(
                        "F-Art Opens Recruitment for SP26 – SHOW YOUR UNIQUE STYLE!\n" +
                                "Are you ready to become a new “color” and join F-Art in creating extraordinary things?\n" +
                                "F-Art is looking for you — someone who believes they can be an artist!\n" +
                                "WHO CAN APPLY?\n" +
                                "All students who:\n" +
                                "Have a passion for any form of art (drawing, design, crafts, decoration, stage art, etc.).\n" +
                                "Have the desire to turn ideas into action and are not afraid to challenge themselves.\n" +
                                "Possess a sense of responsibility and a willingness to learn and contribute to the community.\n" +
                                "WHAT WILL YOU GAIN BY JOINING F-ART?\n" +
                                "A creative playground: Freely express and develop your personal style without limitations.\n" +
                                "A full journey from A to Z: Participate directly in brainstorming, designing, and executing major events for the University and the Club.\n" +
                                "Hands-on skills: Receive training and practical experience in Fine Arts, Design, Project Organization, and Teamwork.\n" +
                                "Colorful friendships: Meet like-minded people and create unforgettable memories together.\n" +
                                "REGISTER TODAY!\n" +
                                "Registration Link: [Registration Link]\n" +
                                "Recruitment Period: From [Start Date/Time] to [End Date/Time]\n" +
                                "Format: Interview Round\n" +
                                "Do not let your talent sleep. Let art guide you and join F-Art in adding vibrant colors to your student life!" +
                                "For inquiries, contact us at: [Club Email]",

                        "F-Art",
                        "clone.vyvy.1@gmail.com",
                        List.of(
                                new CreateCommentDataRequest(
                                        "clone.vyvy.111@gmail.com",
                                        "Em ứng tuyển ạ"
                                ),
                                new CreateCommentDataRequest(
                                        "clone.vyvy.11@gmail.com",
                                        "Em cho phép sốp tuyển em vô clb",
                                        List.of(
                                                new CreateCommentDataRequest(
                                                        "clone.vyvy.1@gmail.com",
                                                        "Em cho phép nhưng mà sốp hông tuyển, lêu lêu"
                                                )
                                        )
                                )
                        ),
                        List.of(
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.107@gmail.com",
                                        "WOW"
                                ),
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.1@gmail.com",
                                        "HEART"
                                )
                        ),
                        List.of(
                                "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765454335/z7316140800425_8d375fdeedf187e489ed61578e79b743_cddqkj_fjuxye.jpg",
                                "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765454115/maxresdefault_kkmlrr_gcudin.jpg"
                        )
                ),
                new CreatePostDataRequest(
                            "F-CODER OPENS RECRUITMENT FOR SP26! CODE YOUR FUTURE!\n" +
                                    "Are you passionate about technology? Do you enjoy solving problems with logic? Do you want to turn your ideas " +
                                    "into “speaking” lines of code and create real-world products?\n" +
                                    "F-Coder is looking for Code Creators to join us in conquering the programming world — where even the driest " +
                                    "ideas can be “encoded” into something full of life!\n" +
                                    "WHAT IS F-CODER LOOKING FOR IN YOU?\n" +
                                    "We do not expect you to be an expert. What F-Coder values is:\n" +
                                    "A Passionate Spark: A strong desire to learn about technology and programming.\n" +
                                    "Logical Thinking: Enjoyment in problem-solving and finding optimal solutions.\n" +
                                    "Team Spirit: Willingness to share, support, and grow together.\n" +
                                    "Do not hesitate if you are a complete beginner! From your very first lines of code, we will be here to help " +
                                    "you ignite that passion.\n" +
                                    "EXCLUSIVE BENEFITS WHEN JOINING F-CODER:\n" +
                                    "Skill-Building Environment: Participate in workshops and practice with the latest programming languages and technologies.\n" +
                                    "Bug-Beating Companions: Connect with experienced peers and mentors ready to help you through every bug and every tough deadline.\n" +
                                    "Mindset Development: Strengthen your logical thinking and problem-solving abilities—golden skills for any career path.\n" +
                                    "APPLICATION DETAILS:\n" +
                                    "Register now via: [Recruitment Form Link]\n" +
                                    "Application Deadline: [Day/Month/Year]\n" +
                                    "For inquiries, contact us at: [Club Email]",

                        "F-Coder",
                        "clone.vyvy.101@gmail.com",
                        List.of(
                                new CreateCommentDataRequest(
                                        "clone.vyvy.108@gmail.com",
                                        "CLB toi iu S2"
                                ),
                                new CreateCommentDataRequest(
                                        "clone.vyvy.9@gmail.com",
                                        "Ngành khác có được vô hông ad?",
                                        List.of(
                                                new CreateCommentDataRequest(
                                                        "clone.vyvy.3@gmail.com",
                                                        "Được nha, mọi người học hỏi giao lưu nà"
                                                )
                                        )
                                )
                        ),
                        List.of(
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.105@gmail.com",
                                        "LIKE"
                                ),
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.103@gmail.com",
                                        "HEART"
                                )
                        ),
                        List.of(
                                "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765460510/oxau8it6owdz93bupncy.jpg"
                        )
                ),
                new CreatePostDataRequest(
                        "Are you captivated by the elegance of the tea ceremony, the mystique of the Samurai, or the vibrant world of J-Pop and Anime/Manga?\n" +
                                "Have you ever dreamed of walking under rows of cherry blossoms, savoring a refined cup of matcha, or transforming into your favorite anime character?\n" +
                                "At F-JPC, we do more than learn Japanese—we experience the soul of Japan through every activity, story, and connection.\n" +
                                "This is a community for those who love and seek to deeply understand Japan’s diverse and distinctive culture, from tradition to modern pop culture.\n" +
                                "Let your passion guide you into a space filled with Japanese spirit, where you can learn, share, and make new friends!",

                        "F-JPC",
                        "clone.vyvy.2@gmail.com",
                        List.of(
                                new CreateCommentDataRequest(
                                        "clone.vyvy.10@gmail.com",
                                        "Em muốn tham gia ạ",
                                        List.of(
                                                new CreateCommentDataRequest(
                                                        "clone.vyvy.4@gmail.com",
                                                        "Bạn follow club để nhận thông báo khi có tuyển mem nha! "
                                                )
                                        )
                                )
                        ),
                        List.of(
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.110@gmail.com",
                                        "HAHA"
                                ),
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.12@gmail.com",
                                        "HEART"
                                )
                        ),
                        List.of(
                                "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765454258/images_gnhqzq_u5nnad.jpg"
                        )
                ),
                new CreatePostDataRequest(
                        "BEGIN YOUR JOURNEY OF DISCOVERY!\n" +
                                "F-JPC Opens Recruitment for the SP26 Season – Where Passion Becomes Action\n" +
                                "Are you enthusiastic and eager to turn your love for Japan into real experiences and meaningful contributions?\n" +
                                "F-JPC welcomes you!\n" +
                                "We are looking for members who are ready to learn, contribute, and work together to create memorable events.\n" +
                                "BENEFITS OF JOINING F-JPC:\n" +
                                "Hands-on Experience: Plan and execute Japanese cultural events yourself, from ideation to real-world implementation.\n" +
                                "Skill Enhancement: Significantly improve your Japanese proficiency, organizational skills, communication abilities, and professional teamwork.\n" +
                                "Expanded Connections: Meet and connect with fellow Japan enthusiasts, building a positive environment for learning and enjoyment.\n" +
                                "YOU ONLY NEED RESPONSIBILITY AND A WILLINGNESS TO LEARN.\n" +
                                "F-JPC DOES NOT REQUIRE PRIOR EXPERIENCE!\n" +
                                "APPLICATION DETAILS:\n" +
                                "Register now via: [Recruitment Form Link]\n" +
                                "Application Deadline: [Day/Month/Year]\n" +
                                "For inquiries, contact us at: [Club Email]",

                        "F-JPC",
                        "clone.vyvy.2@gmail.com",
                        List.of(
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.2@gmail.com",
                                        "LIKE"
                                ),
                                new CreatePostInteractionDataRequest(
                                        "clone.vyvy.104@gmail.com",
                                        "HEART"
                                )
                        )
                )
        );
    }
}
