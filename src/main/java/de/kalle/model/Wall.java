package de.kalle.model;

/** Ein Stück Wand (Strecke von (x1, y1) nach (x2, y2)) in cm; Objekte prallen daran ab. */
public record Wall(double x1, double y1, double x2, double y2) {}
