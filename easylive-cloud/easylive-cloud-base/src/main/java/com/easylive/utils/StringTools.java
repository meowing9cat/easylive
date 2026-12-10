package com.easylive.utils;

import com.easylive.exception.BusinessException;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Random;


public class StringTools {

    private static final String RANDOM_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final Random RANDOM = new Random();

    /**
     * 生成指定长度的随机串（大小写字母 + 数字）
     */
    public static String getRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM_CHARS.charAt(RANDOM.nextInt(RANDOM_CHARS.length())));
        }
        return sb.toString();
    }

    public static void checkParam(Object param) {
        try {
            Field[] fields = param.getClass().getDeclaredFields();
            boolean notEmpty = false;
            for (Field field : fields) {
                String methodName = "get" + StringTools.upperCaseFirstLetter(field.getName());
                Method method = param.getClass().getMethod(methodName);
                Object object = method.invoke(param);
                if (object != null && object instanceof String && !StringTools.isEmpty(object.toString())
                        || object != null && !(object instanceof String)) {
                    notEmpty = true;
                    break;
                }
            }
            if (!notEmpty) {
                throw new BusinessException("多参数更新，删除，必须有非空条件");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("校验参数是否为空失败");
        }
    }

    public static String upperCaseFirstLetter(String field) {
        if (isEmpty(field)) {
            return field;
        }
        //如果第二个字母是大写，第一个字母不大写
        if (field.length() > 1 && Character.isUpperCase(field.charAt(1))) {
            return field;
        }
        return field.substring(0, 1).toUpperCase() + field.substring(1);
    }

    /**
     * 检查一个相对于项目文件夹的路径是否合法：
     * 不允许包含 ../ 、..\ 这类向上跳目录的成分，也不允许绝对路径
     */
    public static void checkPathLegal(String path) {
        if (isEmpty(path)) {
            throw new BusinessException("非法路径");
        }
        // 统一分隔符，避免用 ..\ 绕过检查
        String tempPath = path.replace("\\", "/");
        // 绝对路径（以 / 开头或带盘符）一律拒绝
        if (tempPath.startsWith("/") || tempPath.contains(":")) {
            throw new BusinessException("非法路径");
        }
        // 逐段检查，出现 .. 即认为是要跳出项目文件夹
        for (String pathItem : tempPath.split("/")) {
            if ("..".equals(pathItem.trim())) {
                throw new BusinessException("非法路径");
            }
        }
    }

    public static boolean isEmpty(String str) {
        if (null == str || "".equals(str) || "null".equals(str) || "\u0000".equals(str)) {
            return true;
        } else if ("".equals(str.trim())) {
            return true;
        }
        return false;
    }
}

