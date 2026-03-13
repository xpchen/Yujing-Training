/*
 * Copyright (C) 2023 杭州白书科技有限公司
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package xyz.playedu.common.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import xyz.playedu.common.constant.BackendConstant;
import xyz.playedu.common.constant.CommonConstant;
import xyz.playedu.common.constant.ConfigConstant;
import xyz.playedu.common.domain.AppConfig;
import xyz.playedu.common.exception.ServiceException;
import xyz.playedu.common.mapper.AppConfigMapper;
import xyz.playedu.common.service.AppConfigService;
import xyz.playedu.common.types.LdapConfig;
import xyz.playedu.common.types.config.S3Config;
import xyz.playedu.common.util.StringUtil;

@Service
@Log4j2
public class AppConfigServiceImpl extends ServiceImpl<AppConfigMapper, AppConfig>
        implements AppConfigService {

    private Environment environment;

    @Override
    public Map<String, Long> allKeys() {
        return list().stream().collect(Collectors.toMap(AppConfig::getKeyName, AppConfig::getId));
    }

    @Override
    public List<AppConfig> allShow() {
        return list(query().getWrapper().eq("is_hidden", 0));
    }

    private static final Set<String> S3_CONFIG_KEYS = Set.of(
            ConfigConstant.S3_ACCESS_KEY,
            ConfigConstant.S3_SECRET_KEY,
            ConfigConstant.S3_BUCKET,
            ConfigConstant.S3_REGION,
            ConfigConstant.S3_ENDPOINT);

    @Override
    public void saveFromMap(HashMap<String, String> data) {
        Map<String, AppConfig> configs =
                list(query().getWrapper().in("key_name", data.keySet())).stream()
                        .collect(Collectors.toMap(AppConfig::getKeyName, e -> e));
        List<AppConfig> list = new ArrayList<>();
        List<AppConfig> insertList = new ArrayList<>();
        Date now = new Date();

        data.forEach(
                (keyNameValue, keyValueValue) -> {
                    if (keyValueValue == null) {
                        return;
                    }
                    if ("******".equals(keyNameValue)) { // 私密信息默认place
                        return;
                    }
                    AppConfig configItem = configs.get(keyNameValue);
                    if (configItem == null) {
                        // 若为 S3 配置项且库中无记录，则补插一条，避免“存储服务未配置”
                        if (S3_CONFIG_KEYS.contains(keyNameValue)) {
                            AppConfig newConfig = new AppConfig();
                            newConfig.setGroupName("S3存储");
                            newConfig.setKeyName(keyNameValue);
                            newConfig.setKeyValue(keyValueValue);
                            newConfig.setName(keyNameValue.replace("s3.", ""));
                            newConfig.setSort(10);
                            newConfig.setFieldType(BackendConstant.APP_CONFIG_FIELD_TYPE_TEXT);
                            newConfig.setIsHidden(0);
                            newConfig.setIsPrivate(ConfigConstant.S3_SECRET_KEY.equals(keyNameValue) ? 1 : 0);
                            newConfig.setCreatedAt(now);
                            insertList.add(newConfig);
                        }
                        return;
                    }
                    if (keyValueValue.equals(configItem.getKeyValue())) { // 没有变化
                        return;
                    }
                    list.add(
                            new AppConfig() {
                                {
                                    setId(configItem.getId());
                                    setKeyValue(keyValueValue);
                                }
                            });
                });

        if (!insertList.isEmpty()) {
            saveBatch(insertList);
        }
        if (!list.isEmpty()) {
            updateBatchById(list);
        }
    }

    @Override
    public Map<String, String> keyValues() {
        return list(query().getWrapper().eq("is_hidden", 0)).stream()
                .collect(Collectors.toMap(AppConfig::getKeyName, AppConfig::getKeyValue));
    }

    @Override
    public S3Config getS3Config() {
        // 全部的系统配置
        Map<String, String> config = keyValues();

        S3Config s3Config = new S3Config();
        s3Config.setAccessKey(config.get(ConfigConstant.S3_ACCESS_KEY));
        s3Config.setSecretKey(config.get(ConfigConstant.S3_SECRET_KEY));
        s3Config.setBucket(config.get(ConfigConstant.S3_BUCKET));
        s3Config.setEndpoint(config.get(ConfigConstant.S3_ENDPOINT));

        // region解析
        String region = config.get(ConfigConstant.S3_REGION);
        s3Config.setRegion(StringUtil.isEmpty(region) ? null : region);

        return s3Config;
    }

    @Override
    public List<Integer> getAllImageValue() {
        return list(
                        query().getWrapper()
                                .eq("field_type", BackendConstant.APP_CONFIG_FIELD_TYPE_IMAGE)
                                .isNotNull("key_value"))
                .stream()
                .filter(appConfig -> !appConfig.getKeyValue().isEmpty())
                .map(appConfig -> Integer.parseInt(appConfig.getKeyValue()))
                .toList();
    }

    @Override
    public boolean enabledLdapLogin() {
        AppConfig appConfig =
                getOne(query().getWrapper().eq("key_name", ConfigConstant.LDAP_ENABLED));
        return "1".equals(appConfig.getKeyValue());
    }

    @Override
    public Integer defaultAvatar() {
        AppConfig appConfig =
                getOne(query().getWrapper().eq("key_name", ConfigConstant.MEMBER_DEFAULT_AVATAR));
        if (StringUtil.isEmpty(appConfig.getKeyValue())) {
            return CommonConstant.MINUS_ONE;
        }
        return Integer.parseInt(appConfig.getKeyValue());
    }

    @Override
    public LdapConfig ldapConfig() {
        Map<String, String> config = keyValues();

        LdapConfig ldapConfig = new LdapConfig();
        ldapConfig.setEnabled(config.get(ConfigConstant.LDAP_ENABLED).equals("1"));
        ldapConfig.setUrl(config.get(ConfigConstant.LDAP_URL));
        ldapConfig.setAdminUser(config.get(ConfigConstant.LDAP_ADMIN_USER));
        ldapConfig.setAdminPass(config.get(ConfigConstant.LDAP_ADMIN_PASS));
        ldapConfig.setBaseDN(config.get(ConfigConstant.LDAP_BASE_DN));

        if (!ldapConfig.getEnabled()) {
            throw new ServiceException("LDAP服务未启用");
        }

        if (ldapConfig.getUrl().isEmpty()
                || ldapConfig.getAdminUser().isEmpty()
                || ldapConfig.getAdminPass().isEmpty()
                || ldapConfig.getBaseDN().isEmpty()) {
            throw new ServiceException("LDAP服务未配置");
        }

        return ldapConfig;
    }
}
