package com.petstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petstore.entity.TokenBlacklist;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

public interface TokenBlacklistMapper extends BaseMapper<TokenBlacklist> {

    @Select("SELECT COUNT(*) FROM token_blacklist WHERE token_hash = #{hash}")
    int countByHash(@Param("hash") String hash);

    @Insert("INSERT IGNORE INTO token_blacklist (token_hash, expiry_date) VALUES (#{hash}, #{expiry})")
    void insertIgnore(@Param("hash") String hash, @Param("expiry") LocalDateTime expiry);

    @Delete("DELETE FROM token_blacklist WHERE expiry_date < NOW()")
    int deleteExpired();
}
