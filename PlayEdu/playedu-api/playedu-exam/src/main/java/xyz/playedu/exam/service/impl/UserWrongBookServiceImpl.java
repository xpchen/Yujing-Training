package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.playedu.exam.domain.Qu;
import xyz.playedu.exam.domain.UserWrongBook;
import xyz.playedu.exam.mapper.UserWrongBookMapper;
import xyz.playedu.exam.service.QuService;
import xyz.playedu.exam.service.UserWrongBookService;

@Service
public class UserWrongBookServiceImpl extends ServiceImpl<UserWrongBookMapper, UserWrongBook> implements UserWrongBookService {

    @Autowired
    private QuService quService;

    @Override
    public void addBook(Integer userId, String quId) {
        UserWrongBook book = getOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserWrongBook>()
                .eq(UserWrongBook::getUserId, userId)
                .eq(UserWrongBook::getQuId, quId), false);
        Qu qu = quService.getById(quId);
        if (qu == null) {
            return;
        }
        if (book == null) {
            book = new UserWrongBook();
            book.setUserId(userId);
            book.setTitle(qu.getContent());
            book.setQuId(quId);
            book.setWrongCount(1);
            Integer maxSort = findMaxSort(userId);
            book.setSort(maxSort + 1);
            save(book);
        } else {
            book.setWrongCount(book.getWrongCount() + 1);
            updateById(book);
        }
    }

    private Integer findMaxSort(Integer userId) {
        UserWrongBook one = getOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserWrongBook>()
                .eq(UserWrongBook::getUserId, userId).last(" ORDER BY sort DESC LIMIT 1 "), false);
        return one == null ? 0 : (one.getSort() != null ? one.getSort() : 0);
    }
}
