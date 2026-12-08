package game;

import graphics.models.*;

import game.two.*;
import game.three.*;

public abstract class Ship extends Entity
{
	int health;
	
	public Ship(Ship2D entity2d, Ship3D entity3d, Model3D model, Path path, int health)
	{
		super(entity2d, entity3d, model, path);
		
		this.health = health;
	}
	
	public Ship2D get2D() { return (Ship2D) entity2d; }
	
	public Ship3D get3D() { return (Ship3D) entity3d; }
}