package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.exam.domain.UserWrongBook;

public interface UserWrongBookService extends IService<UserWrongBook> {

    /** 加入错题本，userId 为 PlayEdu users.id */
    void addBook(Integer userId, String quId);
}
