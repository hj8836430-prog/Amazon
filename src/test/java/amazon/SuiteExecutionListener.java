package amazon;

import org.testng.IExecutionListener;

public class SuiteExecutionListener implements IExecutionListener {

    @Override
    public void onExecutionStart() {
        System.out.println("===== Test Suite Execution Started =====");
    }

    @Override
    public void onExecutionFinish() {
        System.out.println("===== Complete Test Run Finished =====");
    }
}
