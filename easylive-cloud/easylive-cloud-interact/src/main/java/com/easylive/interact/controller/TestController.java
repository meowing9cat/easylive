package com.easylive.interact.controller;

import com.easylive.base.entity.vo.ResponseVO;
import com.easylive.common.controller.ABaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController("TestController")
@RequestMapping("/test")
public class TestController extends ABaseController {

	@RequestMapping("/fun")
	public ResponseVO loadDataList(){
		return getSuccessResponseVO("Hello World");
	}

}