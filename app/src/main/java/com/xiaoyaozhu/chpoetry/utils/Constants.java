package com.xiaoyaozhu.chpoetry.utils;

import java.util.ArrayList;
import java.util.Arrays;

public class Constants {
    public static final ArrayList<String> DYNASTY_JSON_FILE_NAME = new ArrayList<>(Arrays.asList(
            "works.json", "works三国.json", "works五代十国.json", "works元.json", "works南北朝.json", "works周.json", "works唐.json",
            "works商.json", "works宋.json", "works明.json", "works晋.json", "works汉.json", "works清.json", "works现代.json",
            "works秦.json", "works辽.json", "works金.json", "works隋.json"
    ));

    public static final ArrayList<String> DYNASTY_JSON_FILE_NAME_1 = new ArrayList<>(Arrays.asList(
            "works元.json", "works唐.json"

    ));//110805

    public static final ArrayList<String> DYNASTY_JSON_FILE_NAME_2 = new ArrayList<>(Arrays.asList(
            "works三国.json", "works五代十国.json", "works南北朝.json", "works周.json",
            "works商.json", "works晋.json", "works汉.json", "works现代.json",
            "works秦.json", "works辽.json", "works金.json", "works隋.json"
    ));//19632

    public static final ArrayList<String> DYNASTY_JSON_FILE_NAME_3 = new ArrayList<>(Arrays.asList(
            "works宋.json", "works明.json", "works清.json"
    ));//712497

    public static final String DYNASTY_JSON_FILE_NAME_4 = "works.json"; //842934
    public static final String AUTHOR_JSON_FILE_NAME = "authors.json";

    public static final ArrayList<String> STRINGS_DIALOG = new ArrayList<>(Arrays.asList(
            "这个选项暂时没用哦",
            "这个选项暂时没用噢",
            "这个选项暂时是个摆设啦，别点啦",
            "？",
            "我看你是吃的太撑了",
            "这个选项真没啥用，你点它干啥",
            "好好好，这么玩是吧"
    ));

    public static final String IS_SHOW_REFRESH_FAB ="isShowRefreshFab";
    public static final String IS_SHOW_ADD_TO_CATEGORY = "isShowAddToCategory";
    public static final String IS_SHOW_ADD_TO_FAVORITE = "isShowAddToFavorite";
    public static final String IS_SHOW_READ_FAB = "isShowReadFab";
    public static final String IS_SHOW_RECITE_FAB = "isShowReciteFab";
    public static final String IS_SHOW_SHARE_FAB = "isShowShareFab";
    
    // 动画设置相关
    public static final String ENABLE_POEM_SWITCH_ANIMATION = "enable_poem_switch_animation";
    public static final String ENABLE_LEAF_CLICK_ANIMATION = "enable_leaf_click_animation";
    public static final String POEM_SWITCH_ANIMATION_STYLE = "poem_switch_animation_style";
    public static final String POEM_SWITCH_DURATION = "poem_switch_duration";
    
    // TTS设置相关
    public static final String TTS_ENGINE = "tts_engine";
    public static final String TTS_SPEECH_RATE = "tts_speech_rate";
    public static final String TTS_PITCH = "tts_pitch";
    public static final String TTS_VOICE_TYPE = "tts_voice_type";
    public static final String TTS_LOCALE = "tts_locale";

    // 导航头相关
    public static final String NAV_HEADER_IMAGE = "nav_header_image";
    public static final String IS_CIRCLE_CROP = "isCircleCrop";
    public static final String NAV_HEADER_IMAGE_URI = "nav_header_image_uri";
    public static final String NAV_HEADER_TITLE = "nav_header_title";
    public static final String NAV_HEADER_SUBTITLE = "nav_header_subtitle";
    public static final String DEFAULT_NAV_HEADER_TITLE = "by逍遥竹";
    public static final String DEFAULT_NAV_HEADER_SUBTITLE = "让开心的故事就这样开场";
    public static final String TEXT_SIZE = "textSize";

    // 背景设置相关
    public static final String BACK_HOME = "back_home";
    public static final String BACK_POEM_DETAIL = "back_poem_detail";
    public static final String BACK_FAVORITE = "back_favorite";
    public static final String BACK_LIBRARY = "back_library";
    public static final String BACK_POET = "back_poet";
    public static final String BACK_CATEGORIES = "back_categories";
    public static final String BACK_CATEGORIES_DETAIL = "back_categories_detail";
    public static final String BACK_HOME_URI = "back_home_uri";
    public static final String BACK_POEM_DETAIL_URI = "back_poem_detail_uri";
    public static final String BACK_FAVORITE_URI = "back_favorite_uri";
    public static final String BACK_LIBRARY_URI = "back_library_uri";
    public static final String BACK_POET_URI = "back_poet_uri";
    public static final String BACK_CATEGORIES_URI = "back_categories_uri";
    public static final String BACK_CATEGORIES_DETAIL_URI = "back_categories_detail_uri";

    public static final int REQUEST_PICK_IMAGE = 1001;
    public static final int REQUEST_PICK_BACK_HOME = 1002;
    public static final int REQUEST_PICK_BACK_POEM_DETAIL = 1003;
    public static final int REQUEST_PICK_BACK_FAVORITE = 1004;
    public static final int REQUEST_PICK_BACK_LIBRARY = 1005;
    public static final int REQUEST_PICK_BACK_POET = 1006;
    public static final int REQUEST_PICK_BACK_CATEGORIES = 1007;
    public static final int REQUEST_PICK_BACK_CATEGORIES_DETAIL= 1008;

    public static final int REQUEST_CAMERA = 2002;

    public static final String HOME_FRAGMENT = "HomeFragment";
    public static final String CATEGORIES_FRAGMENT = "CategoriesFragment";
    public static final String CATEGORY_DETAIL_FRAGMENT = "CategoryDetailFragment";
    public static final String FAVORITE_FRAGMENT = "FavoriteFragment";
    public static final String LIBRARY_FRAGMENT = "LibraryFragment";
    public static final String OPTIONS_FRAGMENT = "OptionsFragment";
    public static final String POEM_DETAIL_FRAGMENT = "PoemDetailFragment";
    public static final String POET_FRAGMENT = "PoetFragment";
    public static final String POEM_EDITOR_FRAGMENT = "PoemEditorFragment";
    public static final String TRADITIONAL_FRAGMENT = "TraditionalFragment";

    public static final String HOME_POEM_LAYOUT_OPTIMIZED = "home_poem_layout_optimized";
    public static final String HOME_TEXT_COLOR = "home_text_color";
    public static final String HOME_POEM_TEXT_COLOR = "home_poem_text_color";
    public static final String HOME_SOLAR_TEXT_COLOR = "home_solar_text_color";
    public static final String DEFAULT_HOME_TEXT_COLOR = "#FF000000"; // 默认黑色
    public static final String TOOLBAR_COLOR = "toolbar_color";
    public static final String STATUS_BAR_COLOR = "status_bar_color";

    public static final String POEM = "poem";
    public static final String POET_ID = "poet_id";
    public static final String POET = "poet";
    public static final String CATEGORY = "category";
    public static final String CATEGORY_ID = "category_id";
    public static final String CATEGORY_NAME = "category_name";

    public static final String IS_POEM_LOADED = "is_poem_loaded";
    public static final String IS_POET_LOADED = "is_poet_loaded";
    public static final String IS_ENABLE_LEAF_FALL = "is_enable_leaf_fall";

    public static final int NO_POEM_ID = -1; // 默认-1表示新建
}
