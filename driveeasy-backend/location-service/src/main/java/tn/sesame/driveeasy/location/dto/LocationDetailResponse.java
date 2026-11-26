package tn.sesame.driveeasy.location.dto;

import tn.sesame.driveeasy.location.remote.ClientDto;
import tn.sesame.driveeasy.location.remote.VehiculeDto;

/** Détail enrichi : la location + le client + le véhicule (agrégés depuis les 2 autres services). */
public record LocationDetailResponse(LocationResponse location, ClientDto client, VehiculeDto vehicule) {}
