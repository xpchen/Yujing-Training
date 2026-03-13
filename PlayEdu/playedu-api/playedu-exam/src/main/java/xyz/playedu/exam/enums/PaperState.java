package xyz.playedu.exam.enums;

/**
 * 试卷状态
 */
public final class PaperState {
    /** 考试中 */
    public static final int ING = 0;
    /** 待阅卷 */
    public static final int WAIT_OPT = 1;
    /** 已完成 */
    public static final int FINISHED = 2;

    private PaperState() {}
}
