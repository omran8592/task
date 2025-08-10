/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package printerqueuesimulation;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class PrinterQueueSimulation {
    public static void main(String[] args) {
        BlockingQueue<String> queue = new LinkedBlockingQueue<>();

        Thread sender = new Thread(new Sender(queue));
        Thread printer1 = new Thread(new Printer(queue, "Printer 1"));
        Thread printer2 = new Thread(new Printer(queue, "Printer 2"));

        sender.start();
        printer1.start();
        printer2.start();
    }
}

class Sender implements Runnable {
    private final BlockingQueue<String> queue;

    public Sender(BlockingQueue<String> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        String[] messages = {
                "hello everyone!",
                "java is awesome",
                "multi-threading is fun",
                "good luck with your code!",
                "done"
        };

        for (String msg : messages) {
            try {
                queue.put(msg);
                Thread.sleep(500); // Simulate delay
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

class Printer implements Runnable {
    private final BlockingQueue<String> queue;
    private final String printerName;

    public Printer(BlockingQueue<String> queue, String name) {
        this.queue = queue;
        this.printerName = name;
    }

    @Override
    public void run() {
        while (true) {
            try {
                String msg = queue.take();
                if (msg.equalsIgnoreCase("done")) {
                    queue.put("done"); // Let the other printer see it too
                    break;
                }

                String formatted = capitalizeFirst(msg);
                System.out.println(printerName + ": " + formatted + " (length: " + msg.length() + ")");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private String capitalizeFirst(String msg) {
        if (msg == null || msg.isEmpty()) return msg;
        return msg.substring(0, 1).toUpperCase() + msg.substring(1);
    }
}

