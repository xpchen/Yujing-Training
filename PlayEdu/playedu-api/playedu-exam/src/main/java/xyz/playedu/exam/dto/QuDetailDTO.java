package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuDetailDTO extends QuDTO {
    /** 备选项列表 */
    private List<QuAnswerDTO> answerList;
    /** 所属题库ID列表 */
    private List<String> repoIds;
}
