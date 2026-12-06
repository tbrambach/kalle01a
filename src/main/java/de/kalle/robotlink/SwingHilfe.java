package de.kalle.robotlink;

import java.lang.reflect.InvocationTargetException;
import java.util.function.BooleanSupplier;
import javax.swing.SwingUtilities;

/** Hilfsmethoden: Das Spielfeld darf nur auf dem Swing-Thread angefasst werden. */
final class SwingHilfe {

  private static final int POLL_MILLIS = 20;

  private SwingHilfe() {}

  /** Führt die Aufgabe auf dem Swing-Thread aus und wartet, bis sie fertig ist. */
  static void imSwingThread(Runnable aufgabe) {
    ProgrammStopp.pruefe();
    if (SwingUtilities.isEventDispatchThread()) {
      aufgabe.run();
      return;
    }
    try {
      SwingUtilities.invokeAndWait(aufgabe);
    } catch (InvocationTargetException e) {
      if (e.getCause() instanceof RuntimeException) {
        throw (RuntimeException) e.getCause();
      }
      throw new IllegalStateException(e.getCause());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  /** Wartet, bis der Roboter nicht mehr beschäftigt ist. */
  static void warteBisFertig(BooleanSupplier istBeschaeftigt) {
    boolean[] beschaeftigt = {true};
    while (beschaeftigt[0]) {
      ProgrammStopp.pruefe();
      imSwingThread(() -> beschaeftigt[0] = istBeschaeftigt.getAsBoolean());
      try {
        Thread.sleep(POLL_MILLIS);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      }
    }
  }
}
