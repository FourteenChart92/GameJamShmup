package game;

import graphics.models.*;

import game.two.*;
import game.three.*;

public abstract class Projectile extends Entity
{
	int damage;
	
	public Projectile(Projectile2D entity2d, Projectile3D entity3d, Model3D model, Path path, int damage)
	{
		super(entity2d, entity3d, model, path);
		
		this.damage = damage;
	}
	
	public Projectile2D get2D() { return (Projectile2D) entity2d; }
	
	public Projectile3D get3D() { return (Projectile3D) entity3d; }
}