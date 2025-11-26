public class WaterTankController {

    private State state = State.SLEEP; // 初始认为在休眠
    private double temperature = 25.0; // 当前水温
    private boolean hasWater = true;   // 是否有水
    private boolean powerOn = false;   // 电源是否打开

    public State getState() {
        return state;
    }

    public double getTemperature() {
        return temperature;
    }

    public boolean isHasWater() {
        return hasWater;
    }

    public boolean isPowerOn() {
        return powerOn;
    }

    /**
     * 时间事件：每天 7 点进入恒温过程，23 点休眠
     */
    public void onTime(int hour) {
        if (hour == 23) {
            // 23:00 断电休眠
            powerOn = false;
            state = State.SLEEP;
            System.out.println("23:00 到达，进入休眠状态 SLEEP，断电。");
        } else if (hour == 7) {
            // 7:00 进入监测状态
            state = State.MONITORING;
            System.out.println("07:00 到达，进入监测状态 MONITORING。");
            checkSensors();
        }
    }

    /**
     * 传感器：更新水温
     */
    public void onTempChanged(double newTemp) {
        this.temperature = newTemp;
        System.out.println("温度变化，当前温度 = " + temperature);
        checkSensors();
    }

    /**
     * 传感器：水量变化
     */
    public void onWaterChanged(boolean hasWater) {
        this.hasWater = hasWater;
        System.out.println("水量变化，当前 hasWater = " + hasWater);
        checkSensors();
    }

    /**
     * 故障：水箱烧坏
     */
    public void onBurnOut() {
        System.out.println("水箱烧坏，进入维修状态 REPAIR。");
        powerOn = false;
        state = State.REPAIR;
    }

    /**
     * 维修完成
     */
    public void onRepairDone() {
        if (state == State.REPAIR) {
            System.out.println("维修完成，回到监测状态 MONITORING。");
            state = State.MONITORING;
            checkSensors();
        }
    }

    /**
     * 根据当前状态和传感器值决定是否切换状态
     */
    private void checkSensors() {
        switch (state) {
            case MONITORING -> handleMonitoring();
            case NOWATER -> handleNoWater();
            case HEATING -> handleHeating();
            case SLEEP, REPAIR -> {
                // 休眠和维修状态不响应普通传感器事件
            }
        }
    }

    private void handleMonitoring() {
        if (temperature < 20 && hasWater) {
            // tempChanged [T < 20 ∧ hasWater] / 打开电源
            powerOn = true;
            state = State.HEATING;
            System.out.println("进入 HEATING，加热中，电源已打开。");
        } else if (temperature < 20 && !hasWater) {
            // tempChanged [T < 20 ∧ !hasWater] / 不加热
            powerOn = false;
            state = State.NOWATER;
            System.out.println("进入 NOWATER，无水不加热。");
        } else {
            // 20~100 之间，保持监测
            System.out.println("保持 MONITORING 状态。");
        }
    }

    private void handleNoWater() {
        if (hasWater && temperature < 20) {
            // waterDetected [hasWater ∧ T < 20] / 打开电源
            powerOn = true;
            state = State.HEATING;
            System.out.println("补水完成且温度低，进入 HEATING，开始加热。");
        } else {
            System.out.println("仍然处于 NOWATER 或温度不需要加热。");
        }
    }

    private void handleHeating() {
        if (temperature >= 100) {
            // tempChanged [T >= 100] / 断开电源
            powerOn = false;
            state = State.MONITORING;
            System.out.println("水温达到 100°，停止加热，回到 MONITORING。");
        } else if (!hasWater) {
            // 加热过程中如果突然没水，也可以切到 NOWATER（根据老师要求可选）
            powerOn = false;
            state = State.NOWATER;
            System.out.println("加热中发现无水，切换到 NOWATER，停止加热。");
        } else {
            System.out.println("仍在 HEATING，加热中...");
        }
    }
}
