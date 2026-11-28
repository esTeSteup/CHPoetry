package com.xiaoyaozhu.chpoetry.utils;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.SolarTerm;
import java.util.Arrays;
import java.util.List;

public class SolarTermsConstants {
    public static final List<SolarTerm> SOLAR_TERMS = Arrays.asList(
            // 春季
            new SolarTerm(
                    "立春",
                    "时间在2月3-5日之间，该时视太阳位于黄经315°",
                    R.drawable.spring_start,
                    "二十四节气之首，立春标志着万物闭藏的冬季已过去，开始进入风和日暖、万物生长的春季。"
            ),
            new SolarTerm(
                    "雨水",
                    "每年的2月19日前后",
                    R.drawable.the_rains,
                    "气温回升、冰雪融化、降水增多，故取名为雨水。雨水三候：“一候獭祭鱼；二候鸿雁来；三候草木萌劝。”"
            ),
            new SolarTerm(
                    "惊蛰",
                    "3月5-7日",
                    R.drawable.insects_awaken,
                    "“二月节，万物出乎震，震为雷，故曰惊蛰。是蛰虫惊而出走矣。”春雷始鸣，惊醒蛰伏于地下越冬的蛰虫，标志着仲春时节的开始。"
            ),
            new SolarTerm(
                    "春分",
                    "在每年的3月20日或21日开始至4月4日（或5日）结束",
                    R.drawable.vernal_equinox,
                    "昼夜几乎相等，春分后北半球昼渐长夜渐短，气温回升快。春分三候：“一候元鸟至；二候雷乃发声；三候始电。”《文水县志》载：“春分日，酿酒拌醋，移花接木。”"
            ),
            new SolarTerm(
                    "清明",
                    "每年阳历4月5日或6日，视太阳到达黄经15°时",
                    R.drawable.clear_and_bright,
                    "气清景明，万物皆显，既是节气又是传统节日，有扫墓祭祖习俗。"
            ),
            new SolarTerm(
                    "谷雨",
                    "每年公历4月19日至21日，视太阳到达黄经30°时为谷雨",
                    R.drawable.grain_rain,
                    "“清明断雪，谷雨断霜 ”，谷雨节气的到来意味着寒潮天气基本结束。雨生百谷，降水明显增加，是播种移苗的最佳时节。"
            ),

            // 夏季
            new SolarTerm(
                    "立夏",
                    "每年5月5日或5月6日，视太阳到达黄经45°",
                    R.drawable.summer_begins,
                    "表示盛夏时节的正式开始，万物至此皆长大。"
            ),
            new SolarTerm(
                    "小满",
                    "每年5月20日到22日之间，视太阳到达黄径60°时",
                    R.drawable.grain_buds,
                    "夏熟作物籽粒开始饱满但未成熟，故称小满。"
            ),
            new SolarTerm(
                    "芒种",
                    "时间点在公历每年6月6日前后，视太阳到达黄经75°时",
                    R.drawable.grain_in_ear,
                    "有芒的麦子快收，有芒的稻子可种，农事繁忙的节气。"
            ),
            new SolarTerm(
                    "夏至",
                    "每年的6月21日或22日，视太阳到达黄经90°时",
                    R.drawable.summer_solstice,
                    "北半球白昼最长的一天，标志着炎热夏季的真正开始。"
            ),
            new SolarTerm(
                    "小暑",
                    "每年7月7日或8日，视太阳到达黄经105°时",
                    R.drawable.slight_heat,
                    "暑，表示炎热的意思，小暑为小热，还不十分热。"
            ),
            new SolarTerm(
                    "大暑",
                    "每年7月22日或23日，视太阳到达黄经120°时",
                    R.drawable.great_heat,
                    "一年中最热的时期，雷阵雨频繁，农作物生长最快。大暑三候：“一候腐草为萤；二候土润溽暑；三候大雨时行。”"
            ),

            // 秋季
            new SolarTerm(
                    "立秋",
                    "每年公历8月7-9日之间，视太阳到达黄经135°时为立秋",
                    R.drawable.autumn_begins,
                    "立秋至，意味着暑去凉来，凉爽的秋季要拉开帷幕了。立秋之时，梧桐树的叶子就会开始落下，因此有\"落叶知秋\"之说，正所谓：“山僧不解数甲子，一叶落知天下秋。”"
            ),
            new SolarTerm(
                    "处暑",
                    "交节时间点在公历8月23日前后，视太阳到达黄经150°",
                    R.drawable.stopping_the_heat,
                    "'处'是终止的意思，表示炎热夏日即将过去。处暑之后，秋意渐浓，正是人们畅游郊野迎秋赏景的好时节。"
            ),
            new SolarTerm(
                    "白露",
                    "公历每年9月7日到9日，视太阳到达黄经165°时",
                    R.drawable.white_dews,
                    "天气转凉，清晨时分地面和叶子上出现露珠，故名白露。"
            ),
            new SolarTerm(
                    "秋分",
                    "一般为每年的9月22或23日",
                    R.drawable.autumn_equinox,
                    "昼夜均而寒暑平，秋分后北半球昼渐短夜渐长。秋分三候：“一候雷始收声；二候蛰虫坯户；三候水始涸”"
            ),
            new SolarTerm(
                    "寒露",
                    "每年10月8日或9日视太阳到达黄经195°时",
                    R.drawable.cold_dews,
                    "露水已寒，将要结冰，是气候从凉爽到寒冷的过渡。"
            ),
            new SolarTerm(
                    "霜降",
                    "每年10月23日前后，视太阳到达黄经210度时",
                    R.drawable.hoar_frost_falls,
                    "天气渐冷、初霜出现，是秋季的最后一个节气。"
            ),

            // 冬季
            new SolarTerm(
                    "立冬",
                    "每年11月7-8日之间，视太阳位于黄经225°时",
                    R.drawable.winter_begins,
                    "细雨生寒未有霜，庭前木叶半青黄。小春此去无多日，何处梅花一绽香。冬季开始，万物收藏，规避寒冷。"
            ),
            new SolarTerm(
                    "小雪",
                    "每年11月21日或11月22日，太阳位于黄经240°时",
                    R.drawable.light_snow,
                    "开始降雪，但雪量不大，故称小雪。"
            ),
            new SolarTerm(
                    "大雪",
                    "每年的12月7或8日，其时视太阳到达黄经255度",
                    R.drawable.heavy_snow,
                    "天气更冷，降雪可能性比小雪时更大了。"
            ),
            new SolarTerm(
                    "冬至",
                    "12月21-23日",
                    R.drawable.winter_solstice,
                    "北半球白昼最短的一天，开始'数九'计算寒天。"
            ),
            new SolarTerm(
                    "小寒",
                    "1月5-7日",
                    R.drawable.slight_cold,
                    "开始进入一年中最寒冷的日子，但还未到极冷。小寒三候：“一候雁北乡；二候鹊始巢；三候雉始”。"
            ),
            new SolarTerm(
                    "大寒",
                    "每年1月20日前后太阳到达黄经300°时为“大寒”",
                    R.drawable.great_cold,
                    "天气寒冷到极点，是一年中最冷的时期。大寒大寒，防风御寒，早喝人参、黄芪酒，晚服杞菊地黄丸"
            )
    );
}