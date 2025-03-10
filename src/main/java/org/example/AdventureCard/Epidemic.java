package org.example.AdventureCard;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import java.util.*;
import org.example.Player;
import org.example.EnumerationType.ConnectionType;

public class Epidemic extends AdventureCard{
    public Epidemic(){

    }

    public void playCard(List<MutablePair<Player, Integer>> ranking){
        for (MutablePair<Player, Integer> pair : ranking){
            Player player = pair.getKey();
            boolean[][] hit = new boolean[player.getShip().getMatrix().length][player.getShip().getMatrix()[0].length];
            for(int r = 1; r < player.getShip().getMatrix().length; r++){
                for(int c = 1; c < player.getShip().getMatrix()[0].length; c++){
                    Component component = player.getShip().getMatrix()[r][c];
                    if(component instanceof Cabine){
                        if(player.getShip().getMatrix()[r][c+1] instanceof Cabine){
                            Cabine cabine1 = (Cabine) player.getShip().getMatrix()[r][c];
                            Cabine cabine2 = (Cabine) player.getShip().getMatrix()[r][c+1];
                            if((cabine1.getRight() == ConnectionType.DOUBLE && cabine2.getLeft() == ConnectionType.DOUBLE) ||
                                    (cabine1.getRight() == ConnectionType.SINGLE || cabine1.getRight() == ConnectionType.UNIVERSAL) &&
                                            (cabine2.getLeft() == ConnectionType.SINGLE || cabine2.getLeft() == ConnectionType.UNIVERSAL)){
                                if(cabine1.getNumAstronauts() > 0 && cabine2.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);          //da cambiare
                                    }
                                    if(hit[r][c+1] == false){
                                        hit[r][c+1] = true;
                                        player.getShip().removeAstronaut(r, c+1, 1);
                                    }
                                }else if(cabine1.hasPurpleAlien() && cabine2.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c+1] == false){
                                        hit[r][c+1] = true;
                                        player.getShip().removeAstronaut(r, c+1, 1);
                                    }
                                }else if(cabine1.hasBrownAlien() && cabine2.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c+1] == false){
                                        hit[r][c+1] = true;
                                        player.getShip().removeAstronaut(r, c+1, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine2.hasPurpleAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c+1] == false){
                                        hit[r][c+1] = true;
                                        player.getShip().removeAstronaut(r, c + 1, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine2.hasBrownAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c+1] == false){
                                        hit[r][c+1] = true;
                                        player.getShip().removeAstronaut(r, c + 1, 1);
                                    }
                                }
                            }
                        }
                        if(player.getShip().getMatrix()[r][c-1] instanceof Cabine){
                            Cabine cabine1 = (Cabine) player.getShip().getMatrix()[r][c];
                            Cabine cabine3 = (Cabine) player.getShip().getMatrix()[r][c-1];
                            if((cabine1.getLeft() == ConnectionType.DOUBLE && cabine3.getRight() == ConnectionType.DOUBLE) ||
                                    (cabine1.getLeft() == ConnectionType.SINGLE || cabine1.getLeft() == ConnectionType.UNIVERSAL) &&
                                            (cabine3.getRight() == ConnectionType.SINGLE || cabine3.getRight() == ConnectionType.UNIVERSAL)){
                                if(cabine1.getNumAstronauts() > 0 && cabine3.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c-1] == false){
                                        hit[r][c-1] = true;
                                        player.getShip().removeAstronaut(r, c - 1, 1);
                                    }
                                }else if(cabine1.hasPurpleAlien() && cabine3.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c-1] == false){
                                        hit[r][c-1] = true;
                                        player.getShip().removeAstronaut(r, c - 1, 1);
                                    }
                                }else if(cabine1.hasBrownAlien() && cabine3.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c-1] == false){
                                        hit[r][c-1] = true;
                                        player.getShip().removeAstronaut(r, c - 1, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine3.hasPurpleAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c-1] == false){
                                        hit[r][c-1] = true;
                                        player.getShip().removeAstronaut(r, c - 1, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine3.hasBrownAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r][c-1] == false){
                                        hit[r][c-1] = true;
                                        player.getShip().removeAstronaut(r, c - 1, 1);
                                    }
                                }
                            }
                        }
                        if(player.getShip().getMatrix()[r+1][c] instanceof Cabine){
                            Cabine cabine1 = (Cabine) player.getShip().getMatrix()[r][c];
                            Cabine cabine4 = (Cabine) player.getShip().getMatrix()[r][c-1];
                            if((cabine1.getBack() == ConnectionType.DOUBLE && cabine4.getFront() == ConnectionType.DOUBLE) ||
                                    (cabine1.getBack() == ConnectionType.SINGLE || cabine1.getBack() == ConnectionType.UNIVERSAL) &&
                                            (cabine4.getFront() == ConnectionType.SINGLE || cabine4.getFront() == ConnectionType.UNIVERSAL)){
                                if(cabine1.getNumAstronauts() > 0 && cabine4.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r+1][c] == false){
                                        hit[r+1][c] = true;
                                        player.getShip().removeAstronaut(r + 1, c, 1);
                                    }
                                }else if(cabine1.hasPurpleAlien() && cabine4.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r+1][c] == false){
                                        hit[r+1][c] = true;
                                        player.getShip().removeAstronaut(r + 1, c, 1);
                                    }
                                }else if(cabine1.hasBrownAlien() && cabine4.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r+1][c] == false){
                                        hit[r+1][c] = true;
                                        player.getShip().removeAstronaut(r + 1, c, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine4.hasPurpleAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r+1][c] == false){
                                        hit[r+1][c] = true;
                                        player.getShip().removeAstronaut(r + 1, c, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine4.hasBrownAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r+1][c] == false){
                                        hit[r+1][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                }
                            }
                        }
                        if(player.getShip().getMatrix()[r-1][c] instanceof Cabine){
                            Cabine cabine1 = (Cabine) player.getShip().getMatrix()[r][c];
                            Cabine cabine5 = (Cabine) player.getShip().getMatrix()[r][c-1];
                            if((cabine1.getFront() == ConnectionType.DOUBLE && cabine5.getBack() == ConnectionType.DOUBLE) ||
                                    (cabine1.getFront() == ConnectionType.SINGLE || cabine1.getFront() == ConnectionType.UNIVERSAL) &&
                                            (cabine5.getBack() == ConnectionType.SINGLE || cabine5.getBack() == ConnectionType.UNIVERSAL)){
                                if(cabine1.getNumAstronauts() > 0 && cabine5.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r-1][c] == false){
                                        hit[r-1][c] = true;
                                        player.getShip().removeAstronaut(r - 1, c, 1);
                                    }
                                }else if(cabine1.hasPurpleAlien() && cabine5.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r-1][c] == false){
                                        hit[r-1][c] = true;
                                        player.getShip().removeAstronaut(r - 1, c, 1);
                                    }
                                }else if(cabine1.hasBrownAlien() && cabine5.getNumAstronauts() > 0){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r-1][c] == false){
                                        hit[r-1][c] = true;
                                        player.getShip().removeAstronaut(r - 1, c, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine5.hasPurpleAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r-1][c] == false){
                                        hit[r-1][c] = true;
                                        player.getShip().removeAstronaut(r - 1, c, 1);
                                    }
                                }else if(cabine1.getNumAstronauts() > 0 && cabine5.hasBrownAlien()){
                                    if(hit[r][c] == false){
                                        hit[r][c] = true;
                                        player.getShip().removeAstronaut(r, c, 1);
                                    }
                                    if(hit[r-1][c] == false){
                                        hit[r-1][c] = true;
                                        player.getShip().removeAstronaut(r - 1, c, 1);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}