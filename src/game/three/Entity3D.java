package game.three;

import org.joml.*;

public class Entity3D
{
	Vector3f pos;
	Hitbox3D[] hitboxes;
	
	public Entity3D(Vector3f pos, Hitbox3D[] hitboxes)
	{
		this.pos = pos;
		this.hitboxes = hitboxes;
	}
	
	public Hitbox3D[] getHitboxes()
	{
		return hitboxes;
	}
	
	public void updatePos(Vector3f pos, Vector3f rot)
	{
		this.pos = pos;
		
		for (Hitbox3D hitbox : hitboxes) {
			hitbox.pos = new Vector3f(this.pos).add(hitbox.offset);
			hitbox.rot = rot;
		}
	}
	
	public boolean colliding(Entity3D other)
	{
		for (Hitbox3D hitbox : hitboxes) {
			for (Hitbox3D oHit : other.hitboxes) {
				if (hitbox.colliding(oHit))
					return true;
			}
		}
		
		return false;
	}
}