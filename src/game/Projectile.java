package game;

import graphics.models.*;

import game.two.*;
import game.three.*;

public abstract class Projectile extends Entity
{
	int damage;
	boolean piercing;
	
	public Projectile(Entity2D entity2d, Entity3D entity3d, Model3D model, Path path, int damage, boolean piercing)
	{
		super(entity2d, entity3d, model, path);
		
		this.damage = damage;
		this.piercing = piercing;
	}
	
	public void collidedShip()
	{
		if(!piercing)
		{
			dying = true;
			timeLeft = 0.5;
			
			stop();
		}
	}
}