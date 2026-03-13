package xyz.playedu.exam.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class PaperAnswerDTO {
    private String paperId;
    private String quId;
    /** 选择题选中的答案ID列表 */
    private List<String> answers;
    /** 主观题答案文本 */
    private String answer;
}
