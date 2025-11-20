package com.project.fcm.conversation_service.models;

import com.project.fcm.conversation_service.models.bases.BaseEntity;
import com.project.fcm.conversation_service.utils.MessageFileListener;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@Entity
@EntityListeners(MessageFileListener.class)
@Table(name = "message_file")
public class MessageFile extends BaseEntity {

    @Column(columnDefinition = "TEXT")
    private String fileUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id")
    private Message message;

}
