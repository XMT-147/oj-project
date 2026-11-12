package com.oj.friend.service.user;

import com.oj.common.core.domain.PageQueryDTO;
import com.oj.common.core.domain.TableDataInfo;

public interface IUserMessageService {
    TableDataInfo list(PageQueryDTO dto);
}
