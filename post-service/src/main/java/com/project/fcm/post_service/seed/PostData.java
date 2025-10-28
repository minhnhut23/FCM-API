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
                        "Bạn thích thả hồn vào màu sắc, nét vẽ, hay những tác phẩm sáng tạo không giới hạn?\n" +
                                "Từ cảm hứng trong lớp học đến khoảnh khắc cùng nhau thắp sáng sân khấu\n" +
                                "Tất cả đều được tạo nên bởi niềm tin: “Ai cũng có thể là nghệ sĩ, nếu dám thể hiện chính mình.\n”" +
                                "Với chúng mình, nghệ thuật không chỉ là những bức tranh hay thiết kế — mà là cách trái tim lên tiếng.\n" +
                                "Ở F-Art, mỗi thành viên là một gam màu riêng biệt, cùng hòa quyện để vẽ nên một bức tranh tập thể đầy sắc sống.\n" +
                                "Vì cuộc sống đẹp hơn khi có sắc màu. Hãy để nghệ thuật dẫn lối và tô điểm thêm màu sắc cho cuộc sống của bạn!\n",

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
                        )
                ),
                new CreatePostDataRequest(
                        "Bạn đam mê công nghệ? Thích giải quyết vấn đề bằng logic? Bạn muốn biến ý tưởng thành những dòng code \"biết nói\"?\n" +
                                "Chào mừng đến với F-Coder\n" +
                                "Từ những con số khô khan, chúng mình tạo ra những ý tưởng đầy sức sống.\n" +
                                "Từ những dòng lệnh vụng về đầu tiên, chúng mình cùng nhau học, cùng nhau lớn.\n" +
                                "Ở đây, có những người bạn sẵn sàng đồng hành qua từng bug, từng deadline.\n" +
                                "Đừng ngần ngại nếu bạn chưa biết gì! Chỉ cần có ngọn lửa đam mê, chúng tôi sẽ cùng bạn thắp sáng nó.",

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
                        )
                ),
                new CreatePostDataRequest(
                        "Bạn bị cuốn hút bởi sự tinh tế của trà đạo, sự huyền bí của Samurai, hay sự sôi động của J-Pop và Anime/Manga?\n" +
                                "Bạn đã bao giờ mơ ước được dạo bước dưới hàng cây hoa anh đào, được thưởng thức một chén trà đạo tinh tế, hay được hóa thân thành nhân vật Anime yêu thích?\n" +
                                "Ở F-JPC, chúng mình không chỉ học tiếng Nhật, mà còn cảm nhận hơi thở của xứ Phù Tang qua từng hoạt động, câu chuyện và con người.\n" +
                                "Là nơi hội tụ của những người yêu mến và muốn tìm hiểu sâu sắc về nền văn hóa đa dạng và độc đáo của Nhật Bản, từ truyền thống đến hiện đại.\n" +
                                "Hãy để niềm đam mê dẫn lối bạn đến một không gian đậm chất Nhật Bản, nơi bạn có thể vừa học hỏi, vừa giao lưu và kết bạn!",

                        "F-JPC",
                        "clone.vyvy.2@gmail.com",
                        List.of(
                                new CreateCommentDataRequest(
                                        "",
                                        ""
                                ),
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
                        )
                ),
                new CreatePostDataRequest(
                        "F-JPC Mở Cổng Tuyển Thành Viên! Bạn Đã Sẵn Sàng \"Nhập Hội\"?" +
                                "F-JPC đang tìm kiếm những thành viên nhiệt huyết và đam mê khám phá" +
                                "Chờ đón bạn tại các ban:\n" +
                                "BAN CHUYÊN MÔN VĂN HÓA: Nghiên cứu và chuẩn bị nội dung về Lịch sử, Phong tục, Ẩm thực,...\n" +
                                "BAN MEDIA & SỰ KIỆN: Thiết kế poster/video, quản lý fanpage, lên kế hoạch và tổ chức các event lớn/nhỏ (Lễ hội, Cosplay, Workshop).\n" +
                                "BAN HỌC THUẬT & NGÔN NGỮ: Hỗ trợ các buổi học tiếng Nhật sơ cấp, chuẩn bị tài liệu và tổ chức các buổi giao lưu học thuật.\n" +
                                "QUYỀN LỢI KHI THAM GIA:\n" +
                                "Trải nghiệm thực tế các khía cạnh văn hóa Nhật Bản mà không cần phải đến Nhật.\n" +
                                "Nâng cao kỹ năng làm việc nhóm, tổ chức sự kiện và giao tiếp.\n" +
                                "Mở rộng mối quan hệ với những người chung đam mê.\n" +
                                "Đừng ngần ngại nộp đơn! Chúng tôi cần sự nhiệt tình của bạn, chứ không cần kinh nghiệm!" +
                                "ĐĂNG KÝ NGAY TẠI LINK: [Link Form Tuyển Thành Viên]" +
                                "Hạn chót nộp đơn: [Ngày/Tháng/Năm] " +
                                "Mọi thắc mắc xin liên hệ: [Email của CLB]",

                        "F-JPC",
                        "clone.vyvy.2@gmail.com",
                        List.of(
                                new CreateCommentDataRequest(
                                        "",
                                        ""
                                ),
                                new CreateCommentDataRequest(
                                        "",
                                        "",
                                        List.of(
                                                new CreateCommentDataRequest(
                                                        "",
                                                        ""
                                                )
                                        )
                                )
                        ),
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
