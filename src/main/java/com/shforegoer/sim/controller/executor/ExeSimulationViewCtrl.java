package com.shforegoer.sim.controller.executor;

import com.jfoenix.controls.JFXButton;
import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXRedirect;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.commons.entity.FXRedirectParam;
import com.shforegoer.sim.model.PO.ExecutionPO;
import com.shforegoer.sim.service.SimulationService;
import com.shforegoer.sim.utils.*;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

@FXController(path = "fxml/executor/ExeSimulation.fxml")
public class ExeSimulationViewCtrl extends FXBaseController {
    private static String SimFolder = System.getProperty("user.dir") + File.separator;

    private Integer maxTime = 20;  //最大等待次数，每次2秒，默认总共40秒

    @FXML
    private TextField simDuration;

    @FXML
    private JFXButton startBTN, stopBTN, resetBTN, faultBTN;

    @FXML
    private ProgressBar progressBar;

    @FXML
    private TextArea simLog;

    private ExeMainFrameViewCtrl frameCtrl;

    private SimulationService simulationService = new SimulationService();
    private static ExecutionPO exec;

    private Service service = new Service() {
        @Override
        protected Task createTask() {
            return createWorker();
        }
    };

    @Override
    public void initialize() throws Exception {
        ChangeListener<Number> widthListener = (observableValue, oldWidth, newWidth)->{
            progressBar.setPrefWidth(newWidth.doubleValue() * 0.9);
        };
        widthProperty().addListener(widthListener);
        initICONs();
        simLog.setEditable(false);

        maxTime = Integer.valueOf(ConfigUtils.getConfigValue("waittime", "20"));

        service.messageProperty().addListener((observable, oldValue, newValue) -> {
            String message = service.getMessage();
            simLog.appendText("[" + CommonToolUtil.getDatetime() + "]: " +message+"\n");
        });
        service.addEventHandler(WorkerStateEvent.WORKER_STATE_CANCELLED, event -> {
            stopBTN.setDisable(true);
            resetBTN.setDisable(false);
            BdkeJfxUtils.showWarningAlert("Execution canceled.");
        });

        startBTN.setOnAction(actionEvent -> {
            startBTN.setDisable(true);
            stopBTN.setDisable(false);
            resetBTN.setDisable(true);
            faultBTN.setDisable(true);
            simulationService.setDuration(this.findDuration(simDuration.getText()));
            progressBar.progressProperty().unbind();
            progressBar.progressProperty().bind(service.progressProperty());
            if (!service.isRunning()) {
                service.reset();
                service.start();
            }
        });
        service.workDoneProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.intValue() == 100) {
                startBTN.setDisable(false);
                stopBTN.setDisable(true);
                resetBTN.setDisable(false);
                faultBTN.setDisable(false);
                frameCtrl.refreshMenuTree();
            }
        });

        stopBTN.setDisable(true);
        stopBTN.setOnAction(actionEvent -> {
            if (service.isRunning()) {
                service.cancel();
            }
            /**
             * 管理员taskkill OPNET的Windows进程
             * 如果在其它项目中采用CMD脚本命令方式启动本工具时，需设置工作目录，
             * 即类似 process.directory(new File(workPath));
             * 或 Process proc = Runtime.getRuntime().exec("exe command", null, new File("workPath"));
             */
            try {
                ProcessBuilder processBuilder = new ProcessBuilder("tasklist.exe");
                Process process = processBuilder.start();
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                String processName = ConfigUtils.getConfigValue("opnetprocess.name", "op_runsim.exe,op_runsim_dev.exe");
                String[] processArr = processName.split(",");
                while (null != (line=reader.readLine())) {
                    boolean flag = false;
                    for (String tmp : processArr) {
                        if (line.contains(tmp)) {
                            flag = true;
                        }
                    }
                    if (flag) {
                        String[] arr = line.split("\\s+");
                        processBuilder = new ProcessBuilder("elevate", "Quiet.exe", "taskkill", "/F", "/PID", arr[1]);
                        processBuilder.directory(new File(SimFolder));
                        processBuilder.start();
                    }
                }
                reader.close();
                simLog.appendText("[" + CommonToolUtil.getDatetime() + "]: OPNET simulation process is stopped.\n");
                Thread.sleep(800);
                simLog.appendText("[" + CommonToolUtil.getDatetime() + "]: Collecting current results.\n");
                simulationService.collectSimResults(exec, null, true);
                simulationService.finishExecution(exec);
                simLog.appendText("[" + CommonToolUtil.getDatetime() + "]: Finish Execution.\n");
            } catch (Exception e) {
                e.printStackTrace();
            }
            stopBTN.setDisable(true);
            resetBTN.setDisable(false);
            frameCtrl.refreshMenuTree();
        });

        resetBTN.setOnAction(actionEvent -> {
            frameCtrl.resetExecutor();
        });

        faultBTN.setOnAction(actionEvent -> {
            manageFault();
        });

        if (StringUtils.isNotEmpty(ConfigUtils.getConfigValue("workPath"))) {
            SimFolder = ConfigUtils.getConfigValue("workPath");
        }
    }

    protected void closeThreadpool() {
        this.simulationService.onClose();
    }

    protected void initICONs() {
        this.startBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_START));
        this.stopBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_STOP));
        this.resetBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_REFRESH));
        this.faultBTN.setGraphic(IconConstant.getIconImageView(IconConstant.IMG_SCRIPT));
    }

    /**
     * 创建仿真任务
     * @return
     */
    private Task createWorker() {
        return new Task() {
            @Override
            protected Object call() throws Exception {
                /**
                 * 开始运行，生成一个执行记录
                 */
                updateMessage("Init Executor");
                exec = simulationService.startExecution();
                Thread.sleep(100);
                updateProgress(10, 100);
                /**
                 * 生成拓扑xml文件
                 */
                updateMessage("Building Topology");
                String xmlName = "topo.xml";
                String resMsg = simulationService.generateXMLTopo(exec, xmlName);
                if (StringUtils.isNotEmpty(resMsg)) {
                    updateMessage("Error occur: " + resMsg);
                    simulationService.cancelExecution(exec.getId());
                    cancel();
                }
                File simFolder = new File(SimFolder);
                //移除旧log、json、ot日志文件，创建新log空文件
                File[] jsonFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".json"));
                for (File tmp : jsonFiles) {
                    FileUtils.deleteFile(tmp);
                }
                File[] files = new File[3];
                files[0] = new File(simFolder + File.separator + "opnet.log");
                files[1] = new File(simFolder + File.separator + "opnet_backlog.log");
                files[2] = new File(simFolder + File.separator + "opnet_bandwidth.log");
                for (File tmp : files) {
                    FileUtils.deleteFile(tmp);
                    FileUtils.writeTxt("", tmp.getAbsolutePath());
                }
                File[] otFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".ot"));
                for (File tmp : otFiles) {
                    FileUtils.deleteFile(tmp);
                }
                Thread.sleep(100);
                updateProgress(20, 100);
                /**
                 * 执行仿真程序
                 */
                updateMessage("Running Simulation");
                String dir = ConfigUtils.getConfigValue("workPath");
                File file = new File(dir + xmlName);
                // 使用Runtime类执行cmd命令
                ProcessBuilder pb = new ProcessBuilder();
                pb.command("cmd", "/C", "elevate", "Quiet.exe",
                        "xml_run.bat",
                        file.getAbsolutePath(),
                        "topo4",
                        FileUtils.getParentAbsolutePath(file) + "simconfig.gdf",
                        simulationService.getDuration().toString());
                if (StringUtils.isNotEmpty(dir)) {
                    pb.directory(new File(dir));
                } else {
                    pb.directory(new File(SimFolder));
                }
                Process process = pb.start();
                // 等待命令执行完毕
                process.waitFor();
                // 检查opnet执行情况，是否生成topo4_****.ot文件，未生成说明启动失败，仿真执行ot日志每隔2秒扫描1次，最多20次（40秒）
                File[] runningFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".ot"));
                int fetchNum = 0;
                int workDone = 20;
                while ((null == runningFiles || runningFiles.length < 2) && fetchNum < maxTime) {
                    Thread.sleep(2000);
                    runningFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".ot"));
                    fetchNum++;
                    if (workDone < 30) {
                        workDone = workDone + 1;
                    }
                    updateProgress(workDone, 100);
                }
                if (fetchNum >= 10) {
                    simulationService.cancelExecution(exec.getId());
                    updateMessage("Execution failed, please try again.");
                    this.cancel();
                    return false;
                }

                // 获取命令执行结果，读取命令执行的输出信息
                int fileNum = StringUtils.isNotEmpty(exec.getNotes()) ? Integer.valueOf(exec.getNotes()) : 0;
                File[] mapFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".json"));
                while ((null == mapFiles || mapFiles.length < fileNum)) {
                    Thread.sleep(2000);
                    mapFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".json"));
                    if (workDone < 90) {
                        workDone = workDone + 1;
                    }
                    updateProgress(workDone, 100);
                }
                updateMessage("Simulation Finished");
                /**
                 * 收集解析仿真结果
                 */
                Thread.sleep(100);
                if (workDone < 90) {
                    updateProgress(90, 100);
                }
                updateMessage("Collecting Results");
                int ret = simulationService.collectSimResults(exec, null, false);
                if (-1 == ret) {
                    simulationService.cancelExecution(exec.getId());
                    updateMessage("Cancel Execution");
                    Platform.runLater(() -> {
                        BdkeJfxUtils.showWarningAlert("Fetch simulation files failed.");
                    });
                } else {
                    Thread.sleep(100);
                    simulationService.finishExecution(exec);
                    updateProgress(100, 100);
                    updateMessage("Finish Execution");
                }
                return true;
            }
        };
    }

    /**
     * 仿真时长默认15秒
     * @param text
     * @return
     */
    private Integer findDuration(String text) {
        Integer duration = 15;
        try {
            if (StringUtils.isNotEmpty(text)) {
                duration = Integer.valueOf(text);
            }
        } catch (NumberFormatException nfe) {
            nfe.printStackTrace();
        }
        return duration;
    }

    /**
     * Manage Fault Injection
     */
    @FXML
    @FXRedirect(close = false)  //popup window
    public FXRedirectParam manageFault() {
        FXRedirectParam frp = new FXRedirectParam("ExeFaultInjectionCtrl");
        return frp;
    }

    public void setFrameCtrl(ExeMainFrameViewCtrl frameCtrl) {
        this.frameCtrl = frameCtrl;
    }

    public void refresh() {
        service.reset();
    }
}
