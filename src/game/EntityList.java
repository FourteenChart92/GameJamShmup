package game;

import java.util.List;
import java.util.ArrayList;

public class EntityList
{
	Entity[] entities;
	int highestIndex;
	List<Integer> availableIndices;
	
	public EntityList(int size)
	{
		entities = new Entity[size];
		highestIndex = 0;
		availableIndices = new ArrayList<Integer>();
	}
	
	public int add(Entity e)
	{
		if(highestIndex == entities.length)
			return -1;
		
		if(availableIndices.size() == 0)
		{
			entities[highestIndex] = e;
			highestIndex += 1;
			return highestIndex - 1;
		}
		else
		{
			int lowestIndex = entities.length;
			
			for(int i = 0; i < availableIndices.size(); i += 1)
			{
				lowestIndex = Math.min(lowestIndex, availableIndices.get(i));
			}
			
			entities[lowestIndex] = e;
			availableIndices.remove(Integer.valueOf(lowestIndex));
			
			return lowestIndex;
		}
	}
	
	public boolean remove(Entity e)
	{
		if(e == null)
			return false;
		
		for(int i = 0; i < highestIndex; i += 1)
		{
			if(e != entities[i])
				continue;
			
			entities[i] = null;
			addAvailableIndex(i);
			
			return true;
		}
		
		return false;
	}
	
	public void addAvailableIndex(int index)
	{
		if(index == highestIndex - 1)
		{
			highestIndex -= 1;
		}
		else
		{
			availableIndices.add(Integer.valueOf(index));
		}
	}
	
	public Entity get(int index)
	{
		return entities[index];
	}
	
	public void clear()
	{
		entities = new Entity[entities.length];
		highestIndex = 0;
		availableIndices = new ArrayList<Integer>();
	}
	
	public int size()
	{
		return highestIndex;
	}
	
	public int capacity()
	{
		return entities.length;
	}
}