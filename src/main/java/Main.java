public class Main {
    public static void main(String[] args) {
        WaterTankController controller = new WaterTankController();

        // 早上 7 点启动
        controller.onTime(7);

        // 模拟温度很低，有水
        controller.onTempChanged(15);

        // 模拟逐渐升温
        controller.onTempChanged(60);
        controller.onTempChanged(100);

        // 模拟无水情况
        controller.onWaterChanged(false);
        controller.onTempChanged(10);

        // 补水
        controller.onWaterChanged(true);
        controller.onTempChanged(15);

        // 晚上 23 点休眠
        controller.onTime(23);

        // 第二天 7 点再次进入恒温过程
        controller.onTime(7);
        controller.onTempChanged(10);

        // 模拟烧坏
        controller.onBurnOut();
        controller.onRepairDone();
    }
}
