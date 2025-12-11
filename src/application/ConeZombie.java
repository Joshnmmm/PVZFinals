package application;

public class ConeZombie extends Zombie {

  public ConeZombie() {
    super("/Assets/coneheadzombie.gif");

    // Scale cone zombie to appear bigger
    imageView.setScaleX(1.5);
    imageView.setScaleY(1.5);

    health = 200; // stronger than normal zombie
  }
}
