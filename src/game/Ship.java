package game;

import graphics.models.*;

import game.two.*;
import game.three.*;

public abstract class Ship extends Entity
{
	int health;
	
	public Ship(Entity2D entity2d, Entity3D entity3d, Model3D model, Path path, int health)
	{
		super(entity2d, entity3d, model, path);
		
		this.health = health;
	}
	
	// add stuff for when it dies
}